package ch.admin.bazg.prezius.document.application.implementation.publishfileforbusinesspartner;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType;
import ch.admin.bazg.prezius.document.application.ports.external.GetAnalysisOrderPort;
import ch.admin.bazg.prezius.document.application.ports.in.usecase.PublishFileForBusinessPartnerUseCase;
import ch.admin.bazg.prezius.document.application.ports.out.GetAnalysisPositionsPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.DownloadDocumentPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetCharteraOutputDeeplinkPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetInvoicePort;
import ch.admin.bazg.prezius.document.application.ports.out.GetRegistrationPort;
import ch.admin.bazg.prezius.document.application.ports.out.SendNotificationPort;
import ch.admin.bazg.prezius.document.application.ports.out.UploadDocumentPort;
import ch.admin.bazg.prezius.document.config.FeatureFlags;
import ch.admin.bazg.prezius.document.config.TestFeatureManagerProvider;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrderGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPosition;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPositionGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Invoice;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;
import org.togglz.core.context.FeatureContext;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.UUID;

import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.MOCK_NOTIFICATION;
import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.TEST_PROFIL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ActiveProfiles({TEST_PROFIL, MOCK_NOTIFICATION})
@SpringBootTest(classes = {PublishFileForBusinessPartnerHandler.class, TestFeatureManagerProvider.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class PublishFileForBusinessPartnerHandlerIT {

    @MockitoBean
    private GetAnalysisPositionsPort getAnalysisPositionsPort;
    @MockitoBean
    private GetAnalysisOrderPort getAnalysisOrderPort;
    @MockitoBean
    private UploadDocumentPort uploadDocumentPort;
    @MockitoBean
    private DownloadDocumentPort downloadDocumentPort;
    @MockitoBean
    private GetInvoicePort getInvoicePort;
    @MockitoBean
    private GetBusinessPartnerPort getBusinessPartnerPort;
    @MockitoBean
    private GetRegistrationPort getRegistrationPort;
    @MockitoBean
    private GetCharteraOutputDeeplinkPort getCharteraOutputDeeplinkPort;
    @MockitoBean
    private SendNotificationPort sendNotificationPort;

    private final PublishFileForBusinessPartnerHandler handlerUnderTest;
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    private final AnalysisPositionGenerator analysisPositionGenerator = new AnalysisPositionGenerator();
    private final AnalysisOrderGenerator analysisOrderGenerator = new AnalysisOrderGenerator();
    private final RegistrationGenerator registrationGenerator = new RegistrationGenerator();

    @BeforeEach
    void setup() {
        FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_DFEA_3981_EMK_IMPROVEMENT);
    }

    @Test
    void whenDocumentTypeIsInvoice_thenCallCreateInvoiceDocumentPortWithCorrectInput() {
        final byte[] fileContent = new byte[1024];
        final Resource resource = new ByteArrayResource(fileContent);
        final String correlationId = "invoiceId";
        final String fileId = "fileId";
        final Invoice invoice = new Invoice("businessId", "businessPartnerId", "intermediaryBpId");
        when(getInvoicePort.getInvoice(correlationId)).thenReturn(invoice);
        when(downloadDocumentPort.getById(fileId)).thenReturn(resource);

        handlerUnderTest.process(correlationId, fileId, DocumentType.INVOICE);

        final var inputPortCapture = ArgumentCaptor.forClass(UploadDocumentPort.Input.class);
        verify(uploadDocumentPort).upload(inputPortCapture.capture());
        verify(getInvoicePort).getInvoice(correlationId);
        assertThat(inputPortCapture.getValue().documentType()).isEqualTo(DocumentType.INVOICE);
        assertThat(inputPortCapture.getValue().office()).isEqualTo(ControlOffice.CDFC);
        assertThat(inputPortCapture.getValue().groupCorrelationId()).isEqualTo(invoice.businessId());
        assertThat(inputPortCapture.getValue().businessPartnerId()).isEqualTo(invoice.businessPartnerId());
        assertThat(inputPortCapture.getValue().intermediaryBusinessPartnerId()).isEqualTo(invoice.intermediaryBusinessPartnerId());
        assertThat(inputPortCapture.getValue().sourceId()).isEqualTo(fileId);
        assertThat(inputPortCapture.getValue().fileContent()).isEqualTo(fileContent);
        assertThat(inputPortCapture.getValue().language()).isEqualTo("FR");

        //call never
        verify(getBusinessPartnerPort, never()).getById(any());
        verify(getAnalysisPositionsPort, never()).getById(any());
        verify(getAnalysisOrderPort, never()).getById(any());
    }

    @Test
    void givenRegistrationDocumentMarkedForBusinessPartner_whenProcess_thenPublishAndNotify() {
        final String registrationId = UUID.randomUUID().toString();
        final String fileId = "fileId";
        final String documentId = "documentId";
        final String fileName = "registration-document.pdf";
        final byte[] fileContent = new byte[1024];
        final Resource resource = new ByteArrayResource(fileContent);
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY)
                                                                       .toBuilder()
                                                                       .correspondenceLanguage("DE")
                                                                       .build();
        final Registration registration = registrationGenerator.generate(builder -> builder
                .businessPartnerId(businessPartner.id())
                .businessId("RM-12345"));
        final String documentLink = "https://chartera-output/documents";

        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);
        when(downloadDocumentPort.getById(fileId)).thenReturn(resource);
        when(getBusinessPartnerPort.getById(businessPartner.id())).thenReturn(Optional.of(businessPartner));
        when(getCharteraOutputDeeplinkPort.getDocumentDeeplink(fileId, "MBAAB")).thenReturn(documentLink);

        handlerUnderTest.process(new PublishFileForBusinessPartnerUseCase.Input(
                registrationId,
                fileId,
                documentId,
                fileName,
                DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS,
                DocumentSource.REGISTRATION,
                true,
                null
        ));

        final var inputPortCapture = ArgumentCaptor.forClass(UploadDocumentPort.Input.class);
        verify(uploadDocumentPort).upload(inputPortCapture.capture());
        verify(getRegistrationPort).getById(registrationId);
        verify(downloadDocumentPort).getById(fileId);
        verify(getCharteraOutputDeeplinkPort).getDocumentDeeplink(fileId, "MBAAB");
        verify(sendNotificationPort).sendRegistrationDocumentAvailableNotification(
                registration,
                fileName,
                documentId,
                documentLink
        );
        assertThat(inputPortCapture.getValue().documentType()).isEqualTo(DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS);
        assertThat(inputPortCapture.getValue().office()).isEqualTo(ControlOffice.ZEMK);
        assertThat(inputPortCapture.getValue().businessPartnerId()).isEqualTo(businessPartner.id());
        assertThat(inputPortCapture.getValue().intermediaryBusinessPartnerId()).isNull();
        assertThat(inputPortCapture.getValue().sourceId()).isEqualTo(fileId);
        assertThat(inputPortCapture.getValue().groupCorrelationId()).isEqualTo(registration.businessId());
        assertThat(inputPortCapture.getValue().fileContent()).isEqualTo(fileContent);
        assertThat(inputPortCapture.getValue().language()).isEqualTo("DE");
    }

    @Test
    void givenInvalidInput_whenProcess_thenThrowConstraintViolationException() {
        final PublishFileForBusinessPartnerUseCase.Input invalidInput = new PublishFileForBusinessPartnerUseCase.Input(
                null,
                null,
                null,
                null,
                null,
                null,
                false,
                null
        );

        assertThat(VALIDATOR.validate(invalidInput)).hasSize(3);
    }

    @Test
    void givenRegistrationDocumentNotMarkedForBusinessPartner_whenProcess_thenDoNothing() {
        final String registrationId = UUID.randomUUID().toString();

        handlerUnderTest.process(new PublishFileForBusinessPartnerUseCase.Input(
                registrationId,
                "fileId",
                "documentId",
                "document.pdf",
                DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS,
                DocumentSource.REGISTRATION,
                false,
                null
        ));

        verify(getRegistrationPort, never()).getById(any());
        verify(downloadDocumentPort, never()).getById(any());
        verify(uploadDocumentPort, never()).upload(any());
        verify(sendNotificationPort, never()).sendRegistrationDocumentAvailableNotification(any(), any(), any(), any());
    }

    @Test
    void givenRegistrationDocumentHasDifferentSource_whenProcess_thenDoNothing() {
        handlerUnderTest.process(new PublishFileForBusinessPartnerUseCase.Input(
                UUID.randomUUID().toString(),
                "fileId",
                "documentId",
                "document.pdf",
                DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS,
                DocumentSource.REGISTRATION_APPLICATION,
                true,
                null
        ));

        verify(getRegistrationPort, never()).getById(any());
        verify(uploadDocumentPort, never()).upload(any());
        verify(sendNotificationPort, never()).sendRegistrationDocumentAvailableNotification(any(), any(), any(), any());
    }

    @Test
    void givenAuditReportMarkedForBusinessPartner_whenProcess_thenUploadWithoutNotification() {
        final String auditCaseId = UUID.randomUUID().toString();
        final String fileId = "fileId";
        final byte[] fileContent = new byte[1024];
        final Resource resource = new ByteArrayResource(fileContent);
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY)
                                                                       .toBuilder()
                                                                       .correspondenceLanguage("FR")
                                                                       .build();
        when(downloadDocumentPort.getById(fileId)).thenReturn(resource);
        when(getBusinessPartnerPort.getById(businessPartner.id())).thenReturn(Optional.of(businessPartner));

        handlerUnderTest.process(new PublishFileForBusinessPartnerUseCase.Input(
                auditCaseId,
                fileId,
                "documentId",
                "audit-report.pdf",
                DocumentType.AUDIT_REPORT,
                DocumentSource.AUDIT_CASE,
                true,
                businessPartner.id()
        ));

        final var inputPortCapture = ArgumentCaptor.forClass(UploadDocumentPort.Input.class);
        verify(uploadDocumentPort).upload(inputPortCapture.capture());
        verify(downloadDocumentPort).getById(fileId);
        verify(getBusinessPartnerPort).getById(businessPartner.id());
        assertThat(inputPortCapture.getValue().documentType()).isEqualTo(DocumentType.AUDIT_REPORT);
        assertThat(inputPortCapture.getValue().office()).isEqualTo(ControlOffice.ZEMK);
        assertThat(inputPortCapture.getValue().businessPartnerId()).isEqualTo(businessPartner.id());
        assertThat(inputPortCapture.getValue().intermediaryBusinessPartnerId()).isNull();
        assertThat(inputPortCapture.getValue().sourceId()).isEqualTo(fileId);
        assertThat(inputPortCapture.getValue().groupCorrelationId()).isEqualTo(auditCaseId);
        assertThat(inputPortCapture.getValue().fileContent()).isEqualTo(fileContent);
        assertThat(inputPortCapture.getValue().language()).isEqualTo("FR");
        verifyNoInteractions(getCharteraOutputDeeplinkPort, sendNotificationPort);
    }

    @Test
    void givenBusinessPartnerWithoutCorrespondenceLanguage_whenProcessAuditReport_thenUploadInGerman() {
        final String fileId = "fileId";
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY)
                                                                       .toBuilder()
                                                                       .correspondenceLanguage(null)
                                                                       .build();
        when(downloadDocumentPort.getById(fileId)).thenReturn(new ByteArrayResource(new byte[1024]));
        when(getBusinessPartnerPort.getById(businessPartner.id())).thenReturn(Optional.of(businessPartner));

        handlerUnderTest.process(new PublishFileForBusinessPartnerUseCase.Input(
                UUID.randomUUID().toString(),
                fileId,
                "documentId",
                "audit-report.pdf",
                DocumentType.AUDIT_REPORT,
                DocumentSource.AUDIT_CASE,
                true,
                businessPartner.id()
        ));

        final var inputPortCapture = ArgumentCaptor.forClass(UploadDocumentPort.Input.class);
        verify(uploadDocumentPort).upload(inputPortCapture.capture());
        assertThat(inputPortCapture.getValue().language()).isEqualTo("DE");
    }

    @Test
    void givenAuditReportNotMarkedForBusinessPartner_whenProcess_thenDoNothing() {
        handlerUnderTest.process(new PublishFileForBusinessPartnerUseCase.Input(
                UUID.randomUUID().toString(),
                "fileId",
                "documentId",
                "audit-report.pdf",
                DocumentType.AUDIT_REPORT,
                DocumentSource.AUDIT_CASE,
                false,
                "businessPartnerId"
        ));

        verifyNoInteractions(uploadDocumentPort, downloadDocumentPort, getBusinessPartnerPort, getCharteraOutputDeeplinkPort, sendNotificationPort);
    }

    @Test
    void givenAuditReportWithDifferentSource_whenProcess_thenDoNothing() {
        handlerUnderTest.process(new PublishFileForBusinessPartnerUseCase.Input(
                UUID.randomUUID().toString(),
                "fileId",
                "documentId",
                "audit-report.pdf",
                DocumentType.AUDIT_REPORT,
                DocumentSource.REGISTRATION,
                true,
                "businessPartnerId"
        ));

        verifyNoInteractions(uploadDocumentPort, downloadDocumentPort, getBusinessPartnerPort, getCharteraOutputDeeplinkPort, sendNotificationPort);
    }

    @Test
    void givenAuditReportWithoutBusinessPartnerId_whenProcess_thenThrowIllegalStateException() {
        final PublishFileForBusinessPartnerUseCase.Input input = new PublishFileForBusinessPartnerUseCase.Input(
                UUID.randomUUID().toString(),
                "fileId",
                "documentId",
                "audit-report.pdf",
                DocumentType.AUDIT_REPORT,
                DocumentSource.AUDIT_CASE,
                true,
                null
        );

        assertThrows(IllegalStateException.class, () -> handlerUnderTest.process(input));

        verifyNoInteractions(uploadDocumentPort, downloadDocumentPort);
    }

    @Test
    void whenDocumentTypeIsInvoiceGetDocumentPortThrowException_thenThrowException() {
        final String correlationId = "invoiceId";
        final String fileId = "fileId";
        final Invoice invoice = new Invoice("businessId", "businessPartnerId", "intermediaryBpId");
        when(getInvoicePort.getInvoice(correlationId)).thenReturn(invoice);
        when(downloadDocumentPort.getById(fileId)).thenThrow(new UncheckedIOException(new IOException()));

        assertThrows(IllegalStateException.class, () -> handlerUnderTest.process(correlationId, fileId, DocumentType.INVOICE));
    }

    @Test
    void whenDocumentTypeIsTestReport_thenDoNothing() {
        handlerUnderTest.process(UUID.randomUUID().toString(), UUID.randomUUID().toString(), DocumentType.TEST_REPORT);

        verify(uploadDocumentPort, never()).upload(any());
    }

    @Test
    void whenIsTestReportAndFFDisabled_thenCallCreateTestReportDocumentPortWithCorrectInput() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_DFEA_3981_EMK_IMPROVEMENT);
        final UUID positionId = UUID.randomUUID();
        final String fileId = "fileId";
        final byte[] fileContent = new byte[1024];
        final Resource resource = new ByteArrayResource(fileContent);
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY).toBuilder().correspondenceLanguage("IT").build();
        final AnalysisOrder analysisOrder = analysisOrderGenerator.generate(order -> order.analysisType(AnalysisType.CONFORMITY_EVALUATION).businessPartnerId(businessPartner.id()));
        final AnalysisPosition analysisPosition = analysisPositionGenerator.generate(position -> position.orderId(analysisOrder.id()));
        when(getAnalysisPositionsPort.getById(positionId)).thenReturn(analysisPosition);
        when(getAnalysisOrderPort.getById(analysisPosition.orderId())).thenReturn(analysisOrder);
        when(downloadDocumentPort.getById(fileId)).thenReturn(resource);
        when(getBusinessPartnerPort.getById(analysisOrder.businessPartnerId())).thenReturn(Optional.of(businessPartner));

        handlerUnderTest.process(positionId.toString(), fileId, DocumentType.TEST_REPORT);

        final var inputPortCapture = ArgumentCaptor.forClass(UploadDocumentPort.Input.class);
        verify(uploadDocumentPort).upload(inputPortCapture.capture());
        verify(getBusinessPartnerPort).getById(analysisOrder.businessPartnerId());
        verify(getAnalysisPositionsPort).getById(positionId);
        verify(getAnalysisOrderPort).getById(analysisPosition.orderId());
        assertThat(inputPortCapture.getValue().documentType()).isEqualTo(DocumentType.TEST_REPORT);
        assertThat(inputPortCapture.getValue().sourceId()).isEqualTo(positionId.toString());
        assertThat(inputPortCapture.getValue().office()).isEqualTo(analysisOrder.office());
        assertThat(inputPortCapture.getValue().businessPartnerId()).isEqualTo(analysisOrder.businessPartnerId());
        assertThat(inputPortCapture.getValue().intermediaryBusinessPartnerId()).isEqualTo(analysisOrder.intermediaryBusinessPartnerId());
        assertThat(inputPortCapture.getValue().fileContent()).isEqualTo(fileContent);
        assertThat(inputPortCapture.getValue().groupCorrelationId()).isEqualTo(positionId.toString());
        assertThat(inputPortCapture.getValue().language()).isEqualTo("IT");

        //call never
        verify(getInvoicePort, never()).getInvoice(any());
    }
}
