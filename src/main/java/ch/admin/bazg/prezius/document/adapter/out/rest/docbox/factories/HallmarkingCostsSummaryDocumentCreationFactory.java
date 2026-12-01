package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;
import ch.admin.bazg.prezius.document.external.docucom.AdditionalFeeType;
import ch.admin.bazg.prezius.document.external.docucom.AdditionalFeesType;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisPositionsType;
import ch.admin.bazg.prezius.document.external.docucom.CostsSummaryType;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.external.docucom.PreziusType;
import ch.admin.bazg.prezius.document.external.docucom.PricingPositionType;
import ch.admin.bazg.prezius.document.external.docucom.PricingPositionsType;
import ch.admin.bazg.prezius.document.external.docucom.TopicsType;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HallmarkingCostsSummaryDocumentCreationFactory extends AbstractDocumentCreationFactory {

    private final HallmarkingBilling billingDetails;
    private final BusinessPartner businessPartner;
    private final BusinessPartner intermediaryBusinessPartner;
    private final PreziusDocumentTypeEnum docTypeId;
    private final String sourceEnvironment;
    private final ResourceBundleMessageSource messageSource;
    private final String language;

    public HallmarkingCostsSummaryDocumentCreationFactory(
            final PreziusDocumentTypeEnum docType,
            final HallmarkingBilling billingDetails,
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
        costsSummaryType.setPricingPositions(buildPricingPositionsType());
        costsSummaryType.setAnalysisPositions(new AnalysisPositionsType());
        costsSummaryType.setHallmarkingTotalCost(this.getTotalHallmarkingFee().toString());
        costsSummaryType.setAnalysisTotal("");
        costsSummaryType.setAdditionalFees(buildAdditionalFeesType());
        costsSummaryType.setOtherTotalCost(this.getTotalOtherFee().toString());
        costsSummaryType.setGrandTotalCostNoVAT(this.billingDetails.totalCostNoVat().toString());
        costsSummaryType.setGrandTotalSubjectToVAT(this.billingDetails.vat().vatSubjectAmount().toString());
        costsSummaryType.setGrandTotalCostVAT(this.billingDetails.vat().vatAmount().toString());
        costsSummaryType.setGrandTotal(this.billingDetails.totalCostWithVat().toString());
        costsSummaryType.setVATRate(this.billingDetails.vat().vatPercent().toString());
        return costsSummaryType;
    }

    protected PricingPositionsType buildPricingPositionsType() {
        final PricingPositionsType pricingPositionsType = new PricingPositionsType();
        pricingPositionsType.getPricingPosition().addAll(buildPricingPositionTypeList());
        return pricingPositionsType;
    }

    protected List<PricingPositionType> buildPricingPositionTypeList() {
        return this.billingDetails.billingPositions().stream().map(position -> {
            final PricingPositionType pricingPositionType = new PricingPositionType();
            pricingPositionType.setPosition(String.valueOf(position.positionNumber()));
            pricingPositionType.setPunchingType(
                    getLocalizedLabel("label.goods-type." + position.goodsType().name())
                                               );
            pricingPositionType.setPreciousMetals(getPreciousMetalsString(position));
            pricingPositionType.setBatchCount(String.valueOf(position.notContestedBatchCount()));
            pricingPositionType.setPieceCount(String.valueOf(position.notContestedPieceCount()));
            if (position.hallmarkingType() != null) {
                pricingPositionType.setHallmarkingType(
                        getLocalizedLabel("label.hallmarking-type." + position.hallmarkingType().name())
                                                      );
            } else {
                pricingPositionType.setHallmarkingType("-");
            }
            if (position.hallmarkingMethod() != null) {
                pricingPositionType.setHallmarkingMethod(
                        getLocalizedLabel("label.hallmarking-method." + position.hallmarkingMethod().name())
                                                        );
            } else {
                pricingPositionType.setHallmarkingMethod("-");
            }
            pricingPositionType.setCustomerRef(getOrDefaultToEmptyString(position::clientReference));
            pricingPositionType.setHallmarkingUnitCost(String.valueOf(position.pricePerPiece()));
            pricingPositionType.setHallmarkingPositionCost(String.valueOf(position.price()));
            return pricingPositionType;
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

        // Acceptance fee
        if (billingDetails.acceptanceFee().compareTo(BigDecimal.ZERO) != 0) {
            final AdditionalFeeType additionalFeeType = new AdditionalFeeType();
            additionalFeeType.setDesignation(getLocalizedLabel("label.acceptance-fee"));
            additionalFeeType.setQuantity("1");
            additionalFeeType.setFeeUnit(String.valueOf(billingDetails.acceptanceFee()));
            additionalFeeType.setFeePosition(String.valueOf(billingDetails.acceptanceFee()));
            additionalFeeTypeList.add(additionalFeeType);
        }

        // On-site transfer fee
        if (billingDetails.onSiteTransferFee().hours().compareTo(BigDecimal.ZERO) != 0) {
            final AdditionalFeeType additionalFeeType = new AdditionalFeeType();
            additionalFeeType.setDesignation(getLocalizedLabel("label.on-site-transfer-fee"));
            additionalFeeType.setQuantity(String.valueOf(billingDetails.onSiteTransferFee().hours()));
            additionalFeeType.setFeeUnit(PreziusBillingConstants.ON_SITE_TRANSFER_FEE_HOURLY_RATE.toString());
            additionalFeeType.setFeePosition(String.valueOf(billingDetails.onSiteTransferFee().totalPrice()));
            additionalFeeTypeList.add(additionalFeeType);
        }

        // Flat transfer fee
        if (billingDetails.transferFee().compareTo(BigDecimal.ZERO) != 0) {
            final AdditionalFeeType additionalFeeType = new AdditionalFeeType();
            additionalFeeType.setDesignation(getLocalizedLabel("label.flat-transfer-fee"));
            additionalFeeType.setQuantity("1");
            additionalFeeType.setFeeUnit(PreziusBillingConstants.TRANSFER_FEE.toString());
            additionalFeeType.setFeePosition(String.valueOf(billingDetails.transferFee()));
            additionalFeeTypeList.add(additionalFeeType);
        }

        // On-site control fee
        if (billingDetails.onSiteControlHallmarkingFee().hours().compareTo(BigDecimal.ZERO) != 0) {
            final AdditionalFeeType additionalFeeType = new AdditionalFeeType();
            additionalFeeType.setDesignation(getLocalizedLabel("label.on-site-control-fee"));
            additionalFeeType.setQuantity(String.valueOf(billingDetails.onSiteControlHallmarkingFee().hours()));
            additionalFeeType.setFeeUnit(PreziusBillingConstants.ON_SITE_HALLMARKING_FEE_HOURLY_RATE.toString());
            additionalFeeType.setFeePosition(String.valueOf(billingDetails.onSiteControlHallmarkingFee().totalPrice()));
            additionalFeeTypeList.add(additionalFeeType);
        }

        // Complaint fee
        if (billingDetails.complaintControlFee().hours().compareTo(BigDecimal.ZERO) != 0) {
            final AdditionalFeeType additionalFeeType = new AdditionalFeeType();
            additionalFeeType.setDesignation(getLocalizedLabel("label.complaint-fee"));
            additionalFeeType.setQuantity(String.valueOf(billingDetails.complaintControlFee().hours()));
            additionalFeeType.setFeeUnit(PreziusBillingConstants.COMPLAINT_CONTROL_FEE_HOURLY_RATE.toString());
            additionalFeeType.setFeePosition(String.valueOf(billingDetails.complaintControlFee().totalPrice()));
            additionalFeeTypeList.add(additionalFeeType);
        }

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

        // Additional contract fee
        if (billingDetails.additionalContractFee().compareTo(BigDecimal.ZERO) != 0) {
            final AdditionalFeeType additionalFeeType = new AdditionalFeeType();
            additionalFeeType.setDesignation(getLocalizedLabel("label.additional-contract-fee"));
            additionalFeeType.setQuantity("1");
            additionalFeeType.setFeeUnit(String.valueOf(billingDetails.additionalContractFee()));
            additionalFeeType.setFeePosition(String.valueOf(billingDetails.additionalContractFee()));
            additionalFeeTypeList.add(additionalFeeType);
        }

        return additionalFeeTypeList;
    }

    protected String getPreciousMetalsString(final HallmarkingBilling.BillingPosition billingPositionDto) {
        String preciousMetalString = "";
        if (billingPositionDto.gold()) {
            preciousMetalString += "Au,";
        }
        if (billingPositionDto.silver()) {
            preciousMetalString += "Ag,";
        }
        if (billingPositionDto.platinum()) {
            preciousMetalString += "Pt,";
        }
        if (billingPositionDto.palladium()) {
            preciousMetalString += "Pd,";
        }
        if (!preciousMetalString.isEmpty()) {
            preciousMetalString = preciousMetalString.substring(0, preciousMetalString.length() - 1);
        }
        return preciousMetalString;
    }

    protected BigDecimal getTotalHallmarkingFee() {
        return billingDetails.billingPositions().stream()
                             .map(HallmarkingBilling.BillingPosition::price)
                             .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    protected BigDecimal getTotalOtherFee() {
        return this.billingDetails.acceptanceFee()
                                  .add(this.billingDetails.shippingFee())
                                  .add(this.billingDetails.transferFee())
                                  .add(this.billingDetails.onSiteControlHallmarkingFee().totalPrice())
                                  .add(this.billingDetails.onSiteTransferFee().totalPrice())
                                  .add(this.billingDetails.packingFee().totalPrice())
                                  .add(this.billingDetails.complaintControlFee().totalPrice())
                                  .add(this.billingDetails.additionalContractFee());
    }

    protected String getLocalizedLabel(final String code) {
        return messageSource.getMessage(code, null, Locale.of(language.toLowerCase()));
    }

}
