package ch.admin.bazg.prezius.document.application.implementation.createcostsummarydocument;

import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateCostSummaryDocumentUseCase;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetAnalysisBillingPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetHallmarkingBillingPort;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBillingGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBillingGenerator;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Profile;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Profile("test")
@SpringBootTest(classes = CreateCostSummaryDocumentHandler.class)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class CreateCostSummaryDocumentHandlerIT {

    @MockitoBean
    private GetHallmarkingBillingPort getHallmarkingBillingPort;
    @MockitoBean
    private RenderAndUploadDocumentPort renderAndUploadDocumentPort;
    @MockitoBean
    private GetBusinessPartnerPort getBusinessPartnerPort;
    @MockitoBean
    private GetAnalysisBillingPort getAnalysisBillingPort;

    private final CreateCostSummaryDocumentUseCase handlerUnderTest;

    @Test
    void whenTypeHallmarking_thenCallCreateHallmarkingCostSummaryDocumentPort() {
        final UUID orderId = UUID.randomUUID();
        final HallmarkingBillingGenerator hallmarkingBillingGenerator = new HallmarkingBillingGenerator();
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();
        when(getHallmarkingBillingPort.getHallmarkingBilling(orderId)).thenReturn(hallmarkingBilling);
        when(getBusinessPartnerPort.getById(hallmarkingBilling.businessPartnerId())).thenReturn(Optional.of(businessPartner));
        when(getBusinessPartnerPort.getById(hallmarkingBilling.intermediaryBusinessPartnerId())).thenReturn(Optional.of(intermediaryBusinessPartner));

        handlerUnderTest.process(orderId, CreateCostSummaryDocumentUseCase.BillingType.HALLMARKING_ORDER);

        final var inputPortCapture = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.HallmarkingCostSummaryDocumentInput.class);
        verify(getHallmarkingBillingPort).getHallmarkingBilling(orderId);
        verify(getBusinessPartnerPort).getById(hallmarkingBilling.businessPartnerId());
        verify(getBusinessPartnerPort).getById(hallmarkingBilling.intermediaryBusinessPartnerId());
        verify(renderAndUploadDocumentPort).forHallmarkingCostSummaryDocument(inputPortCapture.capture());
        verify(renderAndUploadDocumentPort, never()).forAnalysisCostSummaryDocument(any());
        verify(getAnalysisBillingPort, never()).getAnalysisBilling(any());

        assertThat(inputPortCapture.getValue().billingDetails()).isEqualTo(hallmarkingBilling);
        assertThat(inputPortCapture.getValue().businessPartner()).isEqualTo(businessPartner);
        assertThat(inputPortCapture.getValue().intermediaryBusinessPartner()).isEqualTo(intermediaryBusinessPartner);
    }

    @Test
    void whenHallmarkingOrderAndIntermediaryNull_thenDontCallBusinessPartnerPortForIntermediary() {
        final UUID orderId = UUID.randomUUID();
        final HallmarkingBillingGenerator hallmarkingBillingGenerator = new HallmarkingBillingGenerator();
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(billing -> billing.intermediaryBusinessPartnerId(null));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        when(getHallmarkingBillingPort.getHallmarkingBilling(orderId)).thenReturn(hallmarkingBilling);
        when(getBusinessPartnerPort.getById(hallmarkingBilling.businessPartnerId())).thenReturn(Optional.of(businessPartner));

        handlerUnderTest.process(orderId, CreateCostSummaryDocumentUseCase.BillingType.HALLMARKING_ORDER);

        final var inputPortCapture = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.HallmarkingCostSummaryDocumentInput.class);
        verify(getBusinessPartnerPort, never()).getById(hallmarkingBilling.intermediaryBusinessPartnerId());
        verify(renderAndUploadDocumentPort).forHallmarkingCostSummaryDocument(inputPortCapture.capture());

        assertThat(inputPortCapture.getValue().intermediaryBusinessPartner()).isNull();
    }

    @Test
    void whenBusinessPartnerDontExists_thenThrowException() {
        final UUID orderId = UUID.randomUUID();
        final HallmarkingBillingGenerator hallmarkingBillingGenerator = new HallmarkingBillingGenerator();
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(billing -> billing.intermediaryBusinessPartnerId(null));
        when(getHallmarkingBillingPort.getHallmarkingBilling(orderId)).thenReturn(hallmarkingBilling);
        when(getBusinessPartnerPort.getById(hallmarkingBilling.businessPartnerId())).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> handlerUnderTest.process(orderId, CreateCostSummaryDocumentUseCase.BillingType.HALLMARKING_ORDER));
    }

    @Test
    void whenHallmarkingOrderAndIntermediaryDontExistsButOnBilling_thenThrowException() {
        final UUID orderId = UUID.randomUUID();
        final HallmarkingBillingGenerator hallmarkingBillingGenerator = new HallmarkingBillingGenerator();
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        when(getHallmarkingBillingPort.getHallmarkingBilling(orderId)).thenReturn(hallmarkingBilling);
        when(getBusinessPartnerPort.getById(hallmarkingBilling.businessPartnerId())).thenReturn(Optional.of(businessPartner));
        when(getBusinessPartnerPort.getById(hallmarkingBilling.intermediaryBusinessPartnerId())).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> handlerUnderTest.process(orderId, CreateCostSummaryDocumentUseCase.BillingType.HALLMARKING_ORDER));
    }

    @Test
    void whenTypeAnalysis_thenCallCreateAnalysisCostSummaryDocumentPort() {
        final UUID orderId = UUID.randomUUID();
        final AnalysisBillingGenerator analysisBillingGenerator = new AnalysisBillingGenerator();
        final AnalysisBilling analysisBilling = analysisBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();
        when(getAnalysisBillingPort.getAnalysisBilling(orderId)).thenReturn(analysisBilling);
        when(getBusinessPartnerPort.getById(analysisBilling.businessPartnerId())).thenReturn(Optional.of(businessPartner));
        when(getBusinessPartnerPort.getById(analysisBilling.intermediaryBusinessPartnerId())).thenReturn(Optional.of(intermediaryBusinessPartner));

        handlerUnderTest.process(orderId, CreateCostSummaryDocumentUseCase.BillingType.ANALYSIS_ORDER);

        final var inputPortCapture = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.AnalysisCostSummaryDocumentInput.class);
        verify(getHallmarkingBillingPort, never()).getHallmarkingBilling(any());
        verify(getBusinessPartnerPort).getById(analysisBilling.businessPartnerId());
        verify(getBusinessPartnerPort).getById(analysisBilling.intermediaryBusinessPartnerId());
        verify(renderAndUploadDocumentPort, never()).forHallmarkingCostSummaryDocument(any());
        verify(renderAndUploadDocumentPort).forAnalysisCostSummaryDocument(inputPortCapture.capture());
        verify(getAnalysisBillingPort).getAnalysisBilling(orderId);

        assertThat(inputPortCapture.getValue().billingDetails()).isEqualTo(analysisBilling);
        assertThat(inputPortCapture.getValue().businessPartner()).isEqualTo(businessPartner);
        assertThat(inputPortCapture.getValue().intermediaryBusinessPartner()).isEqualTo(intermediaryBusinessPartner);
    }

    @Test
    void whenTypeApplication_thenCallCreateAnalysisCostSummaryDocumentPort() {
        handlerUnderTest.process(UUID.randomUUID(), CreateCostSummaryDocumentUseCase.BillingType.APPLICATION);
        
        verify(getHallmarkingBillingPort, never()).getHallmarkingBilling(any());
        verify(getBusinessPartnerPort, never()).getById(any());
        verify(getBusinessPartnerPort, never()).getById(any());
        verify(renderAndUploadDocumentPort, never()).forHallmarkingCostSummaryDocument(any());
        verify(renderAndUploadDocumentPort, never()).forAnalysisCostSummaryDocument(any());
        verify(getAnalysisBillingPort, never()).getAnalysisBilling(any());
    }

    @Test
    void whenTypeRegistration_thenNoCostSummaryDocumentIsCreated() {
        handlerUnderTest.process(UUID.randomUUID(), CreateCostSummaryDocumentUseCase.BillingType.REGISTRATION);

        verify(getHallmarkingBillingPort, never()).getHallmarkingBilling(any());
        verify(getBusinessPartnerPort, never()).getById(any());
        verify(renderAndUploadDocumentPort, never()).forHallmarkingCostSummaryDocument(any());
        verify(renderAndUploadDocumentPort, never()).forAnalysisCostSummaryDocument(any());
        verify(getAnalysisBillingPort, never()).getAnalysisBilling(any());
    }

    @Test
    void whenTypeManual_thenNoCostSummaryDocumentIsCreated() {
        handlerUnderTest.process(UUID.randomUUID(), CreateCostSummaryDocumentUseCase.BillingType.MANUAL);

        verify(getHallmarkingBillingPort, never()).getHallmarkingBilling(any());
        verify(getBusinessPartnerPort, never()).getById(any());
        verify(renderAndUploadDocumentPort, never()).forHallmarkingCostSummaryDocument(any());
        verify(renderAndUploadDocumentPort, never()).forAnalysisCostSummaryDocument(any());
        verify(getAnalysisBillingPort, never()).getAnalysisBilling(any());
    }

}
