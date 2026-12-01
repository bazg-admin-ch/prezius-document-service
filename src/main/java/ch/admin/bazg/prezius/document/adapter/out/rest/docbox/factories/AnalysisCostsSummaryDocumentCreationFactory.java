package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.external.docucom.AdditionalFeeType;
import ch.admin.bazg.prezius.document.external.docucom.AdditionalFeesType;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisPositionType;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisPositionsType;
import ch.admin.bazg.prezius.document.external.docucom.CostsSummaryType;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.external.docucom.PreziusType;
import ch.admin.bazg.prezius.document.external.docucom.PricingPositionsType;
import ch.admin.bazg.prezius.document.external.docucom.TopicsType;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AnalysisCostsSummaryDocumentCreationFactory extends AbstractDocumentCreationFactory {

    private final AnalysisBilling billingDetails;
    private final BusinessPartner businessPartner;
    private final BusinessPartner intermediaryBusinessPartner;
    private final PreziusDocumentTypeEnum docTypeId;
    private final String sourceEnvironment;
    private final ResourceBundleMessageSource messageSource;
    private final String language;

    public AnalysisCostsSummaryDocumentCreationFactory(
            final PreziusDocumentTypeEnum docType,
            final AnalysisBilling billingDetails,
            final BusinessPartner businessPartner,
            final BusinessPartner intermediaryBusinessPartner,
            final DocucomSourceEnvironmentEnum sourceEnvironment,
            final String language
                                                      ) {
        if (!docType.equals(PreziusDocumentTypeEnum.APKZB) && !docType.equals(PreziusDocumentTypeEnum.APKZK)) {
            throw new IllegalArgumentException("DocTypeId must be APKZB or APKZK");
        }
        this.docTypeId = docType;
        this.sourceEnvironment = sourceEnvironment.name();
        this.billingDetails = billingDetails;
        this.businessPartner = businessPartner;
        this.intermediaryBusinessPartner = intermediaryBusinessPartner;

        this.messageSource = new ResourceBundleMessageSource();
        this.messageSource.setBasename("lang/messages");

        this.language = language;
    }

    @Override
    public PreziusDocumentTypeEnum getDocTypeId() {
        return docTypeId;
    }

    @Override
    public String getSourceEnvironment() {
        return sourceEnvironment;
    }

    @Override
    public String getSourceId() {
        return billingDetails.orderBusinessId();
    }

    public DocucomType createDocucomType() {
        return buildDocucomType(buildMetadataType(), buildDocumentType(this.businessPartner, this.language));
    }

    @Override
    protected TopicsType buildTopicsType() {
        final TopicsType topicsType = new TopicsType();
        topicsType.setPrezius(buildPreziusType());
        return topicsType;
    }

    protected PreziusType buildPreziusType() {
        final PreziusType preziusType = new PreziusType();
        preziusType.setCostsSummary(buildCostsSummaryType());
        return preziusType;
    }

    protected CostsSummaryType buildCostsSummaryType() {
        final CostsSummaryType costsSummaryType = new CostsSummaryType();
        costsSummaryType.setBusinessId(billingDetails.orderBusinessId());
        costsSummaryType.setClient(getBusinessPartnerName(businessPartner));
        costsSummaryType.setAuthorisedMandator(intermediaryBusinessPartner != null ? getBusinessPartnerName(intermediaryBusinessPartner) : "");
        costsSummaryType.setOffice(getLocalizedLabel("control-office." + billingDetails.office().getName()));
        costsSummaryType.setPricingPositions(new PricingPositionsType());
        costsSummaryType.setAnalysisPositions(buildAnalysisPositionsType());
        costsSummaryType.setHallmarkingTotalCost("");
        costsSummaryType.setAnalysisTotal(this.getTotalAnalysisFee().toString());
        costsSummaryType.setAdditionalFees(buildAdditionalFeesType());
        costsSummaryType.setOtherTotalCost(this.getTotalOtherFee().toString());
        costsSummaryType.setGrandTotalCostNoVAT(this.billingDetails.totalCostNoVat().toString());
        costsSummaryType.setGrandTotalSubjectToVAT(this.billingDetails.vat().vatSubjectAmount().toString());
        costsSummaryType.setGrandTotalCostVAT(this.billingDetails.vat().vatAmount().toString());
        costsSummaryType.setGrandTotal(this.billingDetails.totalCostWithVat().toString());
        costsSummaryType.setVATRate(this.billingDetails.vat().vatPercent().toString());
        return costsSummaryType;
    }

    protected AnalysisPositionsType buildAnalysisPositionsType() {
        final AnalysisPositionsType analysisPositionsType = new AnalysisPositionsType();
        analysisPositionsType.getAnalysisPosition().addAll(buildAnalysisPositionTypeList());
        return analysisPositionsType;
    }

    protected List<AnalysisPositionType> buildAnalysisPositionTypeList() {
        return this.billingDetails.billingPositions().stream().map(position -> {
            final AnalysisPositionType analysisPositionType = new AnalysisPositionType();
            analysisPositionType.setPositionNumber(String.valueOf(position.positionNumber()));
            analysisPositionType.setAnalysisType(
                    getLocalizedLabel("label.analysis-type." + this.billingDetails.analysisType().name()));
            analysisPositionType.setAnalysisOptions(this.billingDetails.analysisOption() != null
                    ? getLocalizedLabel("label.analysis-option." + this.billingDetails.analysisOption().name())
                    : "-");
            analysisPositionType.setPreciousMetals(this.billingDetails.metalsString());
            analysisPositionType.setClientReference(getOrDefaultToEmptyString(this.billingDetails::clientReference));
            analysisPositionType.setDescription(position.description());
            // AnalysisBililngPos is the price of the position. The name is not changeable without BBL involvement.
            analysisPositionType.setAnalysisBililngPos(String.valueOf(position.price()));

            return analysisPositionType;
        }).toList();
    }

    protected AdditionalFeesType buildAdditionalFeesType() {
        final List<AdditionalFeeType> additionalFeeTypeList = buildAdditionalFeeTypeList();
        if (additionalFeeTypeList.isEmpty()) {
            return null;
        }
        final AdditionalFeesType additionalFeesType = new AdditionalFeesType();
        additionalFeesType.getAdditionalFee().addAll(additionalFeeTypeList);
        return additionalFeesType;
    }

    protected List<AdditionalFeeType> buildAdditionalFeeTypeList() {
        final var additionalFeeTypeList = new ArrayList<AdditionalFeeType>();

        // Packing fee
        if (billingDetails.packingFee().hours().compareTo(BigDecimal.ZERO) != 0) {
            final AdditionalFeeType additionalFeeType = new AdditionalFeeType();
            additionalFeeType.setDesignation(getLocalizedLabel("label.packing-fee"));
            additionalFeeType.setQuantity(String.valueOf(billingDetails.packingFee().hours()));
            additionalFeeType.setFeeUnit(PreziusBillingConstants.PACKING_FEE_HOURLY_RATE.toString());
            additionalFeeType.setFeePosition(String.valueOf(billingDetails.packingFee().totalPrice()));
            additionalFeeTypeList.add(additionalFeeType);
        }

        // Shipping fee
        if (billingDetails.shippingFee().compareTo(BigDecimal.ZERO) != 0) {
            final AdditionalFeeType additionalFeeType = new AdditionalFeeType();
            additionalFeeType.setDesignation(getLocalizedLabel("label.shipping-fee"));
            additionalFeeType.setQuantity("1");
            additionalFeeType.setFeeUnit(String.valueOf(billingDetails.shippingFee()));
            additionalFeeType.setFeePosition(String.valueOf(billingDetails.shippingFee()));
            additionalFeeTypeList.add(additionalFeeType);
        }

        return additionalFeeTypeList;
    }

    protected BigDecimal getTotalAnalysisFee() {
        return this.billingDetails.billingPositions().stream()
                .map(AnalysisBilling.AnalysisBillingPosition::price)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    protected BigDecimal getTotalOtherFee() {
        return this.billingDetails.packingFee().totalPrice()
                                  .add(this.billingDetails.shippingFee());
    }

    protected String getLocalizedLabel(final String code) {
        return messageSource.getMessage(code, null, Locale.of(language.toLowerCase()));
    }

}
