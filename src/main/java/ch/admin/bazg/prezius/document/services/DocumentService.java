package ch.admin.bazg.prezius.document.services;

import ch.admin.bazg.prezius.common.domain.order.OrderType;
import ch.admin.bazg.prezius.common.publicEnum.OrderStatus;
import ch.admin.bazg.prezius.document.application.ports.external.GetAnalysisOrderPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetHallmarkingOrdersPort;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final GetHallmarkingOrdersPort getOrdersPort;
    private final GetBusinessPartnerPort getBusinessPartnerPort;
    private final GetAnalysisOrderPort getAnalysisOrderPort;
    private final RenderAndUploadDocumentPort renderAndUploadDocumentPort;


    public void createPreziusIdentificationDocument(final UUID orderId, final OrderType orderType) {
        switch (orderType) {
            case OrderType.HALLMARKING:
                final HallmarkingOrder order = getOrdersPort.getOrderById(orderId);
                this.doCreatePreziusIdentificationDocument(order);
                break;
            case OrderType.ANALYSIS:
                final AnalysisOrder analysisOrder = getAnalysisOrderPort.getById(orderId);
                this.doCreatePreziusAnalysisOrderIdentificationDocument(analysisOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown order type: " + orderType);
        }
    }

    // TODO: At the moment, when the document already exists, Chartera Output doesn't update the document. This update will work if in the future, the document gets updated from Chartera's side
    public void updatePreziusIdentificationDocument(final UUID orderId, final OrderType orderType) {
        switch (orderType) {
            case OrderType.HALLMARKING:
                final HallmarkingOrder order = getOrdersPort.getOrderById(orderId);
                if (order != null && order.status() == OrderStatus.SENT) {
                    doCreatePreziusIdentificationDocument(order);
                }
                break;
            case OrderType.ANALYSIS:
                final var analysisOrder = getAnalysisOrderPort.getById(orderId);
                if (analysisOrder != null && analysisOrder.status().equals(OrderStatus.SENT)) {
                    doCreatePreziusAnalysisOrderIdentificationDocument(analysisOrder);
                }
                break;
            default:
                throw new IllegalArgumentException("Unknown order type: " + orderType);

        }
    }

    private void doCreatePreziusIdentificationDocument(final HallmarkingOrder order) {
        final BusinessPartner businessPartner = this.fetchBusinessPartner(order.businessPartnerId());
        final BusinessPartner intermediaryBusinessPartner = this.fetchIntermediaryBusinessPartner(order.intermediaryBusinessPartnerId());

        renderAndUploadDocumentPort.forHallmarkingIdentificationDocument(new RenderAndUploadDocumentPort.HallmarkingIdentificationDocumentInput(
                order,
                businessPartner,
                intermediaryBusinessPartner
        ));
    }

    private void doCreatePreziusAnalysisOrderIdentificationDocument(final AnalysisOrder order) {
        final BusinessPartner businessPartner = this.fetchBusinessPartner(order.businessPartnerId());
        final BusinessPartner intermediaryBusinessPartner = this.fetchIntermediaryBusinessPartner(order.intermediaryBusinessPartnerId());

        renderAndUploadDocumentPort.forAnalysisIdentificationDocument(new RenderAndUploadDocumentPort.AnalysisIdentificationDocumentInput(
                order,
                businessPartner,
                intermediaryBusinessPartner
        ));
    }

    private BusinessPartner fetchBusinessPartner(final String businessPartnerId) {
        return getBusinessPartnerPort.getById(businessPartnerId)
                              .orElseThrow(() -> new IllegalStateException("BusinessPartner not found"));
    }

    private BusinessPartner fetchIntermediaryBusinessPartner(final String intermediaryBusinessPartnerId) {
        if (intermediaryBusinessPartnerId == null) {
            return null;
        }
        return getBusinessPartnerPort.getById(intermediaryBusinessPartnerId)
                                        .orElseThrow(() -> new IllegalStateException("Intermediary BusinessPartner not found"));
    }

}
