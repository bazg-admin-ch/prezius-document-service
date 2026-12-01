package ch.admin.bazg.prezius.document.application.implementation.createcostsummarydocument;

import ch.admin.bazg.prezius.BillingType;
import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateCostSummaryDocumentUseCase;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetAnalysisBillingPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetHallmarkingBillingPort;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional
@Slf4j
class CreateCostSummaryDocumentHandler implements CreateCostSummaryDocumentUseCase {

    private final GetHallmarkingBillingPort getHallmarkingBillingPort;
    private final GetAnalysisBillingPort getAnalysisBillingPort;
    private final RenderAndUploadDocumentPort renderAndUploadDocumentPort;
    private final GetBusinessPartnerPort getBusinessPartnerPort;

    @Override
    public void process(final UUID billableId, final BillingType billingType) {
        switch (billingType) {
            case HALLMARKING_ORDER -> createHallmarkingCostsSummaryDocument(billableId);
            case ANALYSIS_ORDER -> createAnalysisCostsSummaryDocument(billableId);
            case APPLICATION -> log.debug("Ignore billing type APPLICATION for billableId {} as no cost summary document is created for this billing type.", billableId);
            case MANUAL -> log.debug("Ignore billing type MANUAL for billableId {} as no cost summary document is created for this billing type.", billableId);
            case REGISTRATION -> log.debug("Ignore billing type REGISTRATION for billableId {} as no cost summary document is created for this billing type.", billableId);
        }
    }

    private void createHallmarkingCostsSummaryDocument(final UUID billableId) {
        final HallmarkingBilling billingDetails = getHallmarkingBillingPort.getHallmarkingBilling(billableId);
        final BusinessPartner businessPartner = getBusinessPartner(billingDetails.businessPartnerId());
        renderAndUploadDocumentPort.forHallmarkingCostSummaryDocument(RenderAndUploadDocumentPort.HallmarkingCostSummaryDocumentInput.builder()
                                                                                                                                     .billingDetails(billingDetails)
                                                                                                                                     .businessPartner(businessPartner)
                                                                                                                                     .intermediaryBusinessPartner(getIntermediaryBusinessPartner(
                                                                                                              billingDetails.intermediaryBusinessPartnerId()))
                                                                                                                                     .build());
        log.info("HallmarkingCostsSummaryDocument for hallmarking order {} from office {} and tenant {} is created.",
                 billableId,
                 billingDetails.office().getName(),
                 billingDetails.office().getTenant());
    }

    private void createAnalysisCostsSummaryDocument(final UUID billableId) {
        final AnalysisBilling billingDetails = getAnalysisBillingPort.getAnalysisBilling(billableId);
        final BusinessPartner businessPartner = getBusinessPartner(billingDetails.businessPartnerId());
        renderAndUploadDocumentPort.forAnalysisCostSummaryDocument(RenderAndUploadDocumentPort.AnalysisCostSummaryDocumentInput.builder()
                                                                                                                               .billingDetails(billingDetails)
                                                                                                                               .businessPartner(businessPartner)
                                                                                                                               .intermediaryBusinessPartner(getIntermediaryBusinessPartner(
                                                                                                        billingDetails.intermediaryBusinessPartnerId()))
                                                                                                                               .build());
        log.info("AnalysisCostsSummaryDocument for analysis order {} from office {} and tenant {} is created.",
                 billableId,
                 billingDetails.office().getName(),
                 billingDetails.office().getTenant());
    }

    private BusinessPartner getBusinessPartner(final String businessPartnerId) {
        return getBusinessPartnerPort.getById(businessPartnerId)
                                     .orElseThrow(() -> new IllegalStateException("BusinessPartner not found"));
    }

    private BusinessPartner getIntermediaryBusinessPartner(final String intermediaryBusinessPartnerId) {
        if (intermediaryBusinessPartnerId != null) {
            return getBusinessPartnerPort.getById(intermediaryBusinessPartnerId)
                                         .orElseThrow(() -> new IllegalStateException("Intermediary BusinessPartner not found"));
        }
        return null;
    }
}
