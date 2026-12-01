package ch.admin.bazg.prezius.document.application.implementation.publishtestreport;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType;
import ch.admin.bazg.prezius.document.application.ports.external.GetAnalysisOrderPort;
import ch.admin.bazg.prezius.document.application.ports.out.DownloadDocumentPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetAnalysisPositionsPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetTestReportNumberPort;
import ch.admin.bazg.prezius.document.application.ports.out.UploadDocumentPort;
import ch.admin.bazg.prezius.document.config.FeatureFlags;
import ch.admin.bazg.prezius.document.config.TestFeatureManagerProvider;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrderGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPosition;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPositionGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import lombok.Cleanup;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Profile("test")
@SpringBootTest(classes = {PublishTestReportDocumentHandler.class, TestFeatureManagerProvider.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class PublishTestReportDocumentHandlerTest {

    @MockitoBean
    private GetAnalysisPositionsPort getAnalysisPositionsPort;
    @MockitoBean
    private GetAnalysisOrderPort getAnalysisOrderPort;
    @MockitoBean
    private UploadDocumentPort uploadDocumentPort;
    @MockitoBean
    private DownloadDocumentPort downloadDocumentPort;
    @MockitoBean
    private GetBusinessPartnerPort getBusinessPartnerPort;
    @MockitoBean
    private GetTestReportNumberPort getTestReportNumberPort;

    private final PublishTestReportDocumentHandler handlerUnderTest;

    private final AnalysisPositionGenerator analysisPositionGenerator = new AnalysisPositionGenerator();
    private final AnalysisOrderGenerator analysisOrderGenerator = new AnalysisOrderGenerator();

    @BeforeEach
    void setup() {
        FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_DFEA_3981_EMK_IMPROVEMENT);
    }

    @Test
    void whenFFIsDisabled_thenDoNothing() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_DFEA_3981_EMK_IMPROVEMENT);

        handlerUnderTest.process(UUID.randomUUID());

        verify(uploadDocumentPort, never()).upload(any());
    }

    @ParameterizedTest(name = "Should set the right parameters and right order type {0}")
    @CsvSource({"CONFORMITY_EVALUATION", "DETERMINATION_ON_SAMPLES", "DETERMINATION_ON_MELTING_POINT", "CONFORMITY_EVALUATION_COATING", "EXPERTISE_ON_FINISHED_GOODS",
                "DETERMINATION_COMPOSITION_WITH_LAYERS"})
    void whenAnalysisOrderIsNotInternal_thenCallPublishTestReportDocumentPortWithCorrectInput(final AnalysisType analysisType) {
        final LocalDate fixedDateToday = LocalDate.of(2025, 9, 4);
        @Cleanup final MockedStatic<LocalDate> mockedStatic = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS);
        mockedStatic.when(LocalDate::now).thenReturn(fixedDateToday);
        final UUID positionId = UUID.randomUUID();
        final String mockTestReportNumber = "AN-02-01931-25_D";
        final BusinessPartner mockBusinessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY).toBuilder().correspondenceLanguage("IT").build();
        final AnalysisOrder mockAnalysisOrder = analysisOrderGenerator.generate(order -> order.analysisType(analysisType).businessPartnerId(mockBusinessPartner.id()));
        final AnalysisPosition mockAnalysisPosition = analysisPositionGenerator.generate(position -> position.orderId(mockAnalysisOrder.id()));
        final byte[] fileContent = new byte[1024];
        when(downloadDocumentPort.getLastByDocumentTypeAndId(DocumentType.TEST_REPORT, positionId.toString())).thenReturn(new ByteArrayResource(fileContent));
        when(getBusinessPartnerPort.getById(mockAnalysisOrder.businessPartnerId())).thenReturn(Optional.of(mockBusinessPartner));
        when(getAnalysisPositionsPort.getById(positionId)).thenReturn(mockAnalysisPosition);
        when(getAnalysisOrderPort.getById(mockAnalysisPosition.orderId())).thenReturn(mockAnalysisOrder);
        when(getTestReportNumberPort.getTestReportNumber(positionId)).thenReturn(mockTestReportNumber);

        handlerUnderTest.process(positionId);

        final var inputPortCapture = ArgumentCaptor.forClass(UploadDocumentPort.Input.class);
        verify(uploadDocumentPort).upload(inputPortCapture.capture());
        assertThat(inputPortCapture.getValue().documentType()).isEqualTo(DocumentType.TEST_REPORT);
        assertThat(inputPortCapture.getValue().sourceId()).isEqualTo("250904-PMAN-AN-02-01931-25_D");
        assertThat(inputPortCapture.getValue().office()).isEqualTo(mockAnalysisOrder.office());
        assertThat(inputPortCapture.getValue().businessPartnerId()).isEqualTo(mockAnalysisOrder.businessPartnerId());
        assertThat(inputPortCapture.getValue().intermediaryBusinessPartnerId()).isEqualTo(mockAnalysisOrder.intermediaryBusinessPartnerId());
        assertThat(inputPortCapture.getValue().fileContent()).isEqualTo(fileContent);
        assertThat(inputPortCapture.getValue().groupCorrelationId()).isEqualTo(mockAnalysisOrder.orderBusinessId());
        assertThat(inputPortCapture.getValue().language()).isEqualTo("IT");
    }

    @Test
    void whenOrderIsNotInternalAndCorrespondenceLanguageNotSetOnBp_thenSetDefaultDeLanguage() {
        final UUID positionId = UUID.randomUUID();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY).toBuilder().correspondenceLanguage(null).build();
        final AnalysisOrder analysisOrder = analysisOrderGenerator.generate(order -> order.businessPartnerId(businessPartner.id()));
        final AnalysisPosition analysisPosition = analysisPositionGenerator.generate(position -> position.orderId(analysisOrder.id()));
        when(getAnalysisPositionsPort.getById(positionId)).thenReturn(analysisPosition);
        when(getAnalysisOrderPort.getById(analysisPosition.orderId())).thenReturn(analysisOrder);
        when(downloadDocumentPort.getLastByDocumentTypeAndId(any(), any())).thenReturn(new ByteArrayResource(new byte[1024]));
        when(getBusinessPartnerPort.getById(analysisOrder.businessPartnerId())).thenReturn(Optional.of(businessPartner));

        handlerUnderTest.process(positionId);

        final var inputPortCapture = ArgumentCaptor.forClass(UploadDocumentPort.Input.class);
        verify(uploadDocumentPort).upload(inputPortCapture.capture());
        assertThat(inputPortCapture.getValue().documentType()).isEqualTo(DocumentType.TEST_REPORT);
        assertThat(inputPortCapture.getValue().language()).isEqualTo("DE");
    }

    @Test
    void whenAnalysisTypeIsInternal_thenBusinessPartnerIdsAreNull() {
        final LocalDate fixedDateToday = LocalDate.of(2025, 11, 11);
        try (MockedStatic<LocalDate> mockedStatic = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS)) {
            mockedStatic.when(LocalDate::now).thenReturn(fixedDateToday);
            final UUID positionId = UUID.randomUUID();
            final String mockTestReportNumber = "AN-02-01931-25_D";
            final BusinessPartner mockBusinessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY)
                                                                                .toBuilder()
                                                                                .id("4562")
                                                                                .correspondenceLanguage("DE")
                                                                                .build();
            final BusinessPartner mockIntermediaryBusinessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY)
                                                                                            .toBuilder()
                                                                                            .id("134637")
                                                                                            .correspondenceLanguage("FR")
                                                                                            .build();
            final AnalysisOrder mockAnalysisOrder = analysisOrderGenerator.generate(order -> order
                                                                                            .analysisType(AnalysisType.SAMPLES_FROM_HALLMARKING)
                                                                                            .businessPartnerId(mockBusinessPartner.id())
                                                                                            .intermediaryBusinessPartnerId(mockIntermediaryBusinessPartner.id())
                                                                                   );
            final AnalysisPosition mockAnalysisPosition = analysisPositionGenerator.generate(position -> position.orderId(mockAnalysisOrder.id()));
            final byte[] fileContent = new byte[1024];
            when(downloadDocumentPort.getLastByDocumentTypeAndId(DocumentType.TEST_REPORT, positionId.toString())).thenReturn(new ByteArrayResource(fileContent));
            when(getBusinessPartnerPort.getById(mockAnalysisOrder.businessPartnerId())).thenReturn(Optional.of(mockBusinessPartner));
            when(getAnalysisPositionsPort.getById(positionId)).thenReturn(mockAnalysisPosition);
            when(getAnalysisOrderPort.getById(mockAnalysisPosition.orderId())).thenReturn(mockAnalysisOrder);
            when(getTestReportNumberPort.getTestReportNumber(positionId)).thenReturn(mockTestReportNumber);

            handlerUnderTest.process(positionId);

            final ArgumentCaptor<UploadDocumentPort.Input> captor = ArgumentCaptor.forClass(UploadDocumentPort.Input.class);
            verify(uploadDocumentPort).upload(captor.capture());
            final UploadDocumentPort.Input input = captor.getValue();
            assertThat(input.businessPartnerId()).isEqualTo("dummyvalue");
            assertThat(input.intermediaryBusinessPartnerId()).isNull();
        }
    }
}
