package ch.admin.bazg.prezius.document.services;

import ch.admin.bazg.prezius.common.domain.order.OrderType;
import ch.admin.bazg.prezius.common.publicEnum.OrderStatus;
import ch.admin.bazg.prezius.document.application.ports.external.GetAnalysisOrderPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetHallmarkingOrdersPort;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrderGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrderGenerator;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    private final HallmarkingOrderGenerator hallmarkingOrderGenerator = new HallmarkingOrderGenerator();
    private final AnalysisOrderGenerator analysisOrderGenerator = new AnalysisOrderGenerator();

    @Mock
    private GetHallmarkingOrdersPort getHallmarkingOrdersPort;
    @Mock
    private GetBusinessPartnerPort getBusinessPartnerPort;
    @Mock
    private RenderAndUploadDocumentPort renderAndUploadDocumentPort;
    @Mock
    private GetAnalysisOrderPort getAnalysisOrderPort;

    @InjectMocks
    private DocumentService serviceUnderTest;

    @Test
    void updatePreziusIdentificationDocument_whenOrderIsHallmarking_thenCallToUploadHallmarkingIdentificationDocument() {
        final UUID orderId = UUID.randomUUID();
        final HallmarkingOrder order = hallmarkingOrderGenerator.generate(o -> {
            o.id(orderId);
            o.status(OrderStatus.SENT);
            o.intermediaryBusinessPartnerId(null);
            return o;
        });
        when(getHallmarkingOrdersPort.getOrderById(orderId)).thenReturn(order);

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        when(getBusinessPartnerPort.getById(order.businessPartnerId())).thenReturn(Optional.of(businessPartner));

        assertDoesNotThrow(() -> serviceUnderTest.updatePreziusIdentificationDocument(orderId, OrderType.HALLMARKING));

        verify(renderAndUploadDocumentPort).forHallmarkingIdentificationDocument(argThat(
                input ->
                        input.order().equals(order)
                                && input.intermediaryBusinessPartner() == null
                                && input.businessPartner().equals(businessPartner)
        ));
        verify(renderAndUploadDocumentPort, never()).forAnalysisIdentificationDocument(any());
    }

    @Test
    void updatePreziusIdentificationDocument_whenOrderIsAnalysis_thenCallToUploadHallmarkingIdentificationDocument() {
        final UUID orderId = UUID.randomUUID();
        final AnalysisOrder order = analysisOrderGenerator.generate(o -> {
            o.id(orderId);
            o.intermediaryBusinessPartnerId(null);
            o.status(OrderStatus.SENT);
            return o;
        });
        when(getAnalysisOrderPort.getById(orderId)).thenReturn(order);

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        when(getBusinessPartnerPort.getById(order.businessPartnerId())).thenReturn(Optional.of(businessPartner));

        assertDoesNotThrow(() -> serviceUnderTest.updatePreziusIdentificationDocument(orderId, OrderType.ANALYSIS));

        verify(renderAndUploadDocumentPort).forAnalysisIdentificationDocument(argThat(
                input ->
                        input.order().equals(order)
                                && input.intermediaryBusinessPartner() == null
                                && input.businessPartner().equals(businessPartner)));
        verify(renderAndUploadDocumentPort, never()).forHallmarkingIdentificationDocument(any());
    }

    @Test
    void updatePreziusIdentificationDocument_whenOrderIsHallmarkingAndIntermediaryExists_thenCallToUploadHallmarkingIdentificationDocument() {
        final UUID orderId = UUID.randomUUID();
        final HallmarkingOrder order = hallmarkingOrderGenerator.generate(o -> {
            o.id(orderId);
            o.status(OrderStatus.SENT);
            o.intermediaryBusinessPartnerId("intermediaryId");
            return o;
        });
        when(getHallmarkingOrdersPort.getOrderById(orderId)).thenReturn(order);

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        when(getBusinessPartnerPort.getById(order.businessPartnerId())).thenReturn(Optional.of(businessPartner));
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();
        when(getBusinessPartnerPort.getById(order.intermediaryBusinessPartnerId())).thenReturn(Optional.of(intermediaryBusinessPartner));

        assertDoesNotThrow(() -> serviceUnderTest.updatePreziusIdentificationDocument(orderId, OrderType.HALLMARKING));

        verify(renderAndUploadDocumentPort).forHallmarkingIdentificationDocument(argThat(
                input ->
                        input.order().equals(order)
                                && input.intermediaryBusinessPartner().equals(intermediaryBusinessPartner)
                                && input.businessPartner().equals(businessPartner)
                                                                                        ));
        verify(renderAndUploadDocumentPort, never()).forAnalysisIdentificationDocument(any());
    }

    @Test
    void updatePreziusIdentificationDocument_whenOrderIsAnalysisAndIntermediaryExists_thenCallToUploadHallmarkingIdentificationDocument() {
        final UUID orderId = UUID.randomUUID();
        final AnalysisOrder order = analysisOrderGenerator.generate(o -> {
            o.id(orderId);
            o.intermediaryBusinessPartnerId("intermediaryId");
            o.status(OrderStatus.SENT);
            return o;
        });
        when(getAnalysisOrderPort.getById(orderId)).thenReturn(order);

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        when(getBusinessPartnerPort.getById(order.businessPartnerId())).thenReturn(Optional.of(businessPartner));
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();
        when(getBusinessPartnerPort.getById(order.intermediaryBusinessPartnerId())).thenReturn(Optional.of(intermediaryBusinessPartner));

        assertDoesNotThrow(() -> serviceUnderTest.updatePreziusIdentificationDocument(orderId, OrderType.ANALYSIS));

        verify(renderAndUploadDocumentPort).forAnalysisIdentificationDocument(argThat(
                input ->
                        input.order().equals(order)
                                && input.intermediaryBusinessPartner().equals(intermediaryBusinessPartner)
                                && input.businessPartner().equals(businessPartner)));
        verify(renderAndUploadDocumentPort, never()).forHallmarkingIdentificationDocument(any());
    }

    @Test
    void updatePreziusIdentificationDocument_whenHallmarkingOrderIsNotInStatusSent_thenThenIdentificationDocumentCreationNotCalled() {
        final HallmarkingOrder order = hallmarkingOrderGenerator.generate(o -> {
            o.id(UUID.randomUUID());
            o.status(OrderStatus.IN_PROGRESS);
            return o;
        });
        when(getHallmarkingOrdersPort.getOrderById(order.id())).thenReturn(order);

        assertDoesNotThrow(() -> serviceUnderTest.updatePreziusIdentificationDocument(order.id(), OrderType.HALLMARKING));

        verify(renderAndUploadDocumentPort, never()).forHallmarkingIdentificationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forAnalysisIdentificationDocument(any());
    }

    @Test
    void updatePreziusIdentificationDocument_whenAnalysisOrderIsNotInStatusSent_thenThenIdentificationDocumentCreationNotCalled() {
        final AnalysisOrder order = analysisOrderGenerator.generate(o -> {
            o.id(UUID.randomUUID());
            o.status(OrderStatus.IN_PROGRESS);
            return o;
        });
        when(getAnalysisOrderPort.getById(order.id())).thenReturn(order);

        assertDoesNotThrow(() -> serviceUnderTest.updatePreziusIdentificationDocument(order.id(), OrderType.ANALYSIS));

        verify(renderAndUploadDocumentPort, never()).forHallmarkingIdentificationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forAnalysisIdentificationDocument(any());
    }

    @Test
    void updatePreziusIdentificationDocument_whenHallmarkingOrderNonExistent_thenThenIdentificationDocumentCreationNotCalled() {
        assertDoesNotThrow(() -> serviceUnderTest.updatePreziusIdentificationDocument(UUID.randomUUID(), OrderType.HALLMARKING));

        verify(renderAndUploadDocumentPort, never()).forHallmarkingIdentificationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forAnalysisIdentificationDocument(any());
    }

    @Test
    void updatePreziusIdentificationDocument_whenAnalysisOrderNonExistent_thenThenIdentificationDocumentCreationNotCalled() {
        assertDoesNotThrow(() -> serviceUnderTest.updatePreziusIdentificationDocument(UUID.randomUUID(), OrderType.ANALYSIS));

        verify(renderAndUploadDocumentPort, never()).forHallmarkingIdentificationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forAnalysisIdentificationDocument(any());
    }

}
