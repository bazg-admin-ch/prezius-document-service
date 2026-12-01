package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBillingGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBillingPositionGenerator;
import ch.admin.bazg.prezius.document.external.docucom.AdditionalFeeType;
import ch.admin.bazg.prezius.document.external.docucom.AdditionalFeesType;
import ch.admin.bazg.prezius.document.external.docucom.CostsSummaryType;
import ch.admin.bazg.prezius.document.external.docucom.PreziusType;
import ch.admin.bazg.prezius.document.external.docucom.PricingPositionType;
import ch.admin.bazg.prezius.document.external.docucom.PricingPositionsType;
import ch.admin.bazg.prezius.document.external.docucom.TopicsType;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HallmarkingCostsSummaryDocumentCreationFactoryTest {

    private final HallmarkingBillingGenerator hallmarkingBillingGenerator = new HallmarkingBillingGenerator();
    private final HallmarkingBillingPositionGenerator billingPositionGenerator = new HallmarkingBillingPositionGenerator();

    @Test
    void constructor_whenAPBGBPreziusDocumentType_thenThrowException() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        assertThrows(IllegalArgumentException.class, () -> new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APBGB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        ));
    }

    @Test
    void constructor_whenAPBGKPreziusDocumentType_thenThrowException() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        assertThrows(IllegalArgumentException.class, () -> new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APBGK,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        ));
    }

    @Test
    void buildPreziusType_whenBuild_thenReturnPreziusType() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate();
        final var businessPartner = BusinessPartnerGenerator.generate();
        final var intermediaryBusinessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                intermediaryBusinessPartner,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final PreziusType preziusType = factory.buildPreziusType();
        assertThat(preziusType).isNotNull();
        assertThat(preziusType.getCostsSummary()).isNotNull();
    }

    @Test
    void buildTopicsType_whenBuild_thenReturnTopicsType() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final TopicsType topicsType = factory.buildTopicsType();
        assertThat(topicsType).isNotNull();
        assertThat(topicsType.getPrezius()).isNotNull();
    }

    @Test
    void buildPricingPositionsType_whenBuild_thenReturnPricingPositionsType() {
        final HallmarkingBilling.BillingPosition billingPosition = billingPositionGenerator.generate();
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(b -> b.billingPositions(List.of(billingPosition)));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final PricingPositionsType pricingPositionsType = factory.buildPricingPositionsType();
        assertThat(pricingPositionsType).isNotNull();
        assertThat(pricingPositionsType.getPricingPosition()).hasSize(1);
    }

    @Test
    void buildPricingPositionsType__whenBuildWithNobillingPosition_thenReturnPricingPositionsTypeWithoutPricingPosition() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(billingBuilder -> billingBuilder.billingPositions(List.of()));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final PricingPositionsType pricingPositionsType = factory.buildPricingPositionsType();
        assertThat(pricingPositionsType).isNotNull();
        assertThat(pricingPositionsType.getPricingPosition()).isEmpty();
    }

    @Test
    void buildPricingPositionTypeList_whenBuildWithDefaultGenerator_thenReturnListOfPricingPositionType() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final List<PricingPositionType> pricingPositionTypes = factory.buildPricingPositionTypeList();
        assertThat(pricingPositionTypes).hasSize(1);
        final PricingPositionType type = pricingPositionTypes.getFirst();
        assertThat(type.getPosition()).isEqualTo(String.valueOf(hallmarkingBilling.billingPositions().getFirst().positionNumber()));
        assertThat(type.getPunchingType()).isEqualTo("Andere Waren");
        assertThat(type.getPreciousMetals()).isNotEmpty();
        assertThat(type.getHallmarkingType()).isEqualTo("Waage");
        assertThat(type.getHallmarkingMethod()).isEqualTo("Laser");
        assertThat(type.getCustomerRef()).isNotEmpty();
        assertThat(type.getHallmarkingUnitCost()).isEqualTo(String.valueOf(hallmarkingBilling.billingPositions().getFirst().pricePerPiece()));
        assertThat(type.getHallmarkingPositionCost()).isEqualTo(String.valueOf(hallmarkingBilling.billingPositions().getFirst().price()));
    }

    @Test
    void buildPricingPositionTypeList_whenBuildWithNoTypeAndMethod_thenReturnEmptyTranslations() {
        final HallmarkingBilling.BillingPosition billingPosition = billingPositionGenerator.generate(b -> b.goodsType(GoodsType.WATCH_CASE)
                                                                                                           .hallmarkingType(null)
                                                                                                           .hallmarkingMethod(null));
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(b -> b.billingPositions(List.of(billingPosition)));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final List<PricingPositionType> pricingPositionTypes = factory.buildPricingPositionTypeList();
        assertThat(pricingPositionTypes).hasSize(1);
        final PricingPositionType type = pricingPositionTypes.getFirst();
        assertThat(type.getPosition()).isEqualTo(String.valueOf(hallmarkingBilling.billingPositions().getFirst().positionNumber()));
        assertThat(type.getPunchingType()).isEqualTo("Uhrgehäuse");
        assertThat(type.getHallmarkingType()).isEqualTo("-");
        assertThat(type.getHallmarkingMethod()).isEqualTo("-");
    }

    @Test
    void buildAdditionalFeeTypeList_whenBuildWithEveryAdditionalFeeType_thenReturnListWithAdditionalFeeType() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(b -> b.acceptanceFee(BigDecimal.ONE)
                                                                                                 .onSiteTransferFee(
                                                                                                         new HallmarkingBilling.HourlyRatePrice(BigDecimal.TEN, BigDecimal.ONE))
                                                                                                 .transferFee(BigDecimal.TEN)
                                                                                                 .onSiteControlHallmarkingFee(
                                                                                                         new HallmarkingBilling.HourlyRatePrice(BigDecimal.TEN, BigDecimal.ONE))
                                                                                                 .complaintControlFee(
                                                                                                         new HallmarkingBilling.HourlyRatePrice(BigDecimal.TEN, BigDecimal.ONE))
                                                                                                 .packingFee(
                                                                                                         new HallmarkingBilling.HourlyRatePrice(BigDecimal.TEN, BigDecimal.ONE))
                                                                                                 .shippingFee(BigDecimal.ONE)
                                                                                                 .additionalContractFee(BigDecimal.ONE));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final List<AdditionalFeeType> additionalFeeTypes = factory.buildAdditionalFeeTypeList();
        assertThat(additionalFeeTypes).hasSize(8);
        // Acceptance fee
        final AdditionalFeeType acceptanceFee = additionalFeeTypes.getFirst();
        assertThat(acceptanceFee.getDesignation()).isEqualTo("Übernahmegebühr");
        assertThat(acceptanceFee.getQuantity()).isEqualTo("1");
        assertThat(acceptanceFee.getFeeUnit()).isEqualTo(String.valueOf(hallmarkingBilling.acceptanceFee()));
        assertThat(acceptanceFee.getFeePosition()).isEqualTo(String.valueOf(hallmarkingBilling.acceptanceFee()));
        // On-site transfer fee
        final AdditionalFeeType onsiteTransferFee = additionalFeeTypes.get(1);
        assertThat(onsiteTransferFee.getDesignation()).isEqualTo("Zeitliche Reisekosten für Stempelung vor Ort");
        assertThat(onsiteTransferFee.getQuantity()).isEqualTo(String.valueOf(hallmarkingBilling.onSiteTransferFee().hours()));
        assertThat(onsiteTransferFee.getFeeUnit()).isEqualTo(PreziusBillingConstants.ON_SITE_TRANSFER_FEE_HOURLY_RATE.toString());
        assertThat(onsiteTransferFee.getFeePosition()).isEqualTo(String.valueOf(hallmarkingBilling.onSiteTransferFee().totalPrice()));
        // Flat transfer fee
        final AdditionalFeeType transferFee = additionalFeeTypes.get(2);
        assertThat(transferFee.getDesignation()).isEqualTo("Pauschale Reisekosten für Stempelung vor Ort");
        assertThat(transferFee.getQuantity()).isEqualTo("1");
        assertThat(transferFee.getFeeUnit()).isEqualTo(PreziusBillingConstants.TRANSFER_FEE.toString());
        assertThat(transferFee.getFeePosition()).isEqualTo(String.valueOf(hallmarkingBilling.transferFee()));
        // On-site control fee
        final AdditionalFeeType onSiteControlHallmarkingFee = additionalFeeTypes.get(3);
        assertThat(onSiteControlHallmarkingFee.getDesignation()).isEqualTo("Kontrollgebühr für Stempelung vor Ort");
        assertThat(onSiteControlHallmarkingFee.getQuantity()).isEqualTo(String.valueOf(hallmarkingBilling.onSiteControlHallmarkingFee().hours()));
        assertThat(onSiteControlHallmarkingFee.getFeeUnit()).isEqualTo(PreziusBillingConstants.ON_SITE_HALLMARKING_FEE_HOURLY_RATE.toString());
        assertThat(onSiteControlHallmarkingFee.getFeePosition()).isEqualTo(String.valueOf(hallmarkingBilling.onSiteControlHallmarkingFee().totalPrice()));
        // Complaint fee
        final AdditionalFeeType complaintFee = additionalFeeTypes.get(4);
        assertThat(complaintFee.getDesignation()).isEqualTo("Kontrollkosten aus Grund Beanstandung");
        assertThat(complaintFee.getQuantity()).isEqualTo(String.valueOf(hallmarkingBilling.complaintControlFee().hours()));
        assertThat(complaintFee.getFeeUnit()).isEqualTo(PreziusBillingConstants.COMPLAINT_CONTROL_FEE_HOURLY_RATE.toString());
        assertThat(complaintFee.getFeePosition()).isEqualTo(String.valueOf(hallmarkingBilling.complaintControlFee().totalPrice()));
        // Packing fee
        final AdditionalFeeType packingFee = additionalFeeTypes.get(5);
        assertThat(packingFee.getDesignation()).isEqualTo("Ein-/Auspackenkosten (mehrwertsteuerpflichtig*)");
        assertThat(packingFee.getQuantity()).isEqualTo(String.valueOf(hallmarkingBilling.packingFee().hours()));
        assertThat(packingFee.getFeeUnit()).isEqualTo(PreziusBillingConstants.PACKING_FEE_HOURLY_RATE.toString());
        assertThat(packingFee.getFeePosition()).isEqualTo(String.valueOf(hallmarkingBilling.packingFee().totalPrice()));
        // Shipping fee
        final AdditionalFeeType shippingFee = additionalFeeTypes.get(6);
        assertThat(shippingFee.getDesignation()).isEqualTo("Versandkosten (Post)");
        assertThat(shippingFee.getQuantity()).isEqualTo("1");
        assertThat(shippingFee.getFeeUnit()).isEqualTo(String.valueOf(hallmarkingBilling.shippingFee()));
        assertThat(shippingFee.getFeePosition()).isEqualTo(String.valueOf(hallmarkingBilling.shippingFee()));
        // Additional contract fee
        final AdditionalFeeType additionalContractFee = additionalFeeTypes.get(7);
        assertThat(additionalContractFee.getDesignation()).isEqualTo("Gebühren für Verträge nach Art. 97 und 117a EMKV");
        assertThat(additionalContractFee.getQuantity()).isEqualTo("1");
        assertThat(additionalContractFee.getFeeUnit()).isEqualTo(String.valueOf(hallmarkingBilling.additionalContractFee()));
        assertThat(additionalContractFee.getFeePosition()).isEqualTo(String.valueOf(hallmarkingBilling.additionalContractFee()));
    }

    @Test
    void getPreciousMetalsString_whenBuildWithBillingPosition_thenReturnString() {
        final HallmarkingBilling.BillingPosition billingPosition = billingPositionGenerator.generate(b -> b.gold(true)
                                                                                                           .silver(true)
                                                                                                           .platinum(true)
                                                                                                           .palladium(true)
                                                                                                    );
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(b -> b.billingPositions(List.of(billingPosition)));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );

        assertThat(factory.getPreciousMetalsString(hallmarkingBilling.billingPositions().getFirst())).isEqualTo("Au,Ag,Pt,Pd");
    }

    @Test
    void getPreciousMetalsString_whenBuildWithNoBillingPosition_thenReturnNoString() {
        final HallmarkingBilling.BillingPosition billingPosition = billingPositionGenerator.generate(b -> b.gold(false)
                                                                                                           .silver(false)
                                                                                                           .platinum(false)
                                                                                                           .palladium(false));
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(b -> b.billingPositions(List.of(billingPosition)));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );

        assertThat(factory.getPreciousMetalsString(hallmarkingBilling.billingPositions().getFirst())).isEmpty();
    }

    @Test
    void buildCostsSummaryType_whenBuild_thenReturnCostSummeryType() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final CostsSummaryType costsSummaryType = factory.buildCostsSummaryType();
        assertThat(costsSummaryType).isNotNull();
        assertThat(costsSummaryType.getBusinessId()).isEqualTo(hallmarkingBilling.orderBusinessId());
        assertThat(costsSummaryType.getClient()).isEqualTo("FirstName LastName");
        assertThat(costsSummaryType.getOffice()).isEqualTo("Zentralamt");
        assertThat(costsSummaryType.getPricingPositions()).isNotNull();
        assertThat(costsSummaryType.getHallmarkingTotalCost()).isNotNull();
        assertThat(costsSummaryType.getAdditionalFees()).isNotNull();
        assertThat(costsSummaryType.getOtherTotalCost()).isNotNull();
        assertThat(costsSummaryType.getGrandTotalCostNoVAT()).isEqualTo(hallmarkingBilling.totalCostNoVat().toString());
        assertThat(costsSummaryType.getGrandTotalSubjectToVAT()).isEqualTo(hallmarkingBilling.vat().vatSubjectAmount().toString());
        assertThat(costsSummaryType.getGrandTotalCostVAT()).isEqualTo(hallmarkingBilling.vat().vatAmount().toString());
        assertThat(costsSummaryType.getGrandTotal()).isEqualTo(hallmarkingBilling.totalCostWithVat().toString());
        assertThat(costsSummaryType.getVATRate()).isEqualTo(hallmarkingBilling.vat().vatPercent().toString());
    }

    @Test
    void buildCostsSummaryType__whenBuildWithIntermediaryBusinessPartner_thenReturnCostSummeryTypeWithAuthorizedMandator() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                intermediaryBusinessPartner,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final CostsSummaryType costsSummaryType = factory.buildCostsSummaryType();
        assertThat(costsSummaryType).isNotNull();
        assertThat(costsSummaryType.getBusinessId()).isEqualTo(hallmarkingBilling.orderBusinessId());
        assertThat(costsSummaryType.getClient()).isEqualTo("FirstName LastName");
        assertThat(costsSummaryType.getAuthorisedMandator()).isEqualTo("FirstName LastName");
        assertThat(costsSummaryType.getOffice()).isEqualTo("Zentralamt");
        assertThat(costsSummaryType.getPricingPositions()).isNotNull();
        assertThat(costsSummaryType.getHallmarkingTotalCost()).isNotNull();
        assertThat(costsSummaryType.getAdditionalFees()).isNotNull();
        assertThat(costsSummaryType.getOtherTotalCost()).isNotNull();
        assertThat(costsSummaryType.getGrandTotalCostNoVAT()).isEqualTo(hallmarkingBilling.totalCostNoVat().toString());
        assertThat(costsSummaryType.getGrandTotalSubjectToVAT()).isEqualTo(hallmarkingBilling.vat().vatSubjectAmount().toString());
        assertThat(costsSummaryType.getGrandTotalCostVAT()).isEqualTo(hallmarkingBilling.vat().vatAmount().toString());
        assertThat(costsSummaryType.getGrandTotal()).isEqualTo(hallmarkingBilling.totalCostWithVat().toString());
        assertThat(costsSummaryType.getVATRate()).isEqualTo(hallmarkingBilling.vat().vatPercent().toString());
    }

    @Test
    void constructor_whenBillingPosition_thenGetTotalHallmarkingFee() {
        final HallmarkingBilling.BillingPosition billingPosition1 = billingPositionGenerator.generate(b -> b.price(BigDecimal.valueOf(2)));
        final HallmarkingBilling.BillingPosition billingPosition2 = billingPositionGenerator.generate(b -> b.price(BigDecimal.valueOf(3)));
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(b -> b.billingPositions(List.of(billingPosition1, billingPosition2)));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        assertThat(factory.getTotalHallmarkingFee()).isEqualTo(BigDecimal.valueOf(5));
    }

    @Test
    void constructor_whenBilling_thenReturnTotalOtherFee() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(b ->
            b.acceptanceFee(BigDecimal.valueOf(1))
            .shippingFee(BigDecimal.valueOf(2))
            .transferFee(BigDecimal.valueOf(3))
            .onSiteControlHallmarkingFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.valueOf(4), BigDecimal.ONE))
            .onSiteTransferFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.valueOf(5), BigDecimal.ONE))
            .packingFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.valueOf(6), BigDecimal.ONE))
            .complaintControlFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.valueOf(7), BigDecimal.ONE))
            .additionalContractFee(BigDecimal.valueOf(8))
        );
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        assertThat(factory.getTotalOtherFee()).isEqualTo(BigDecimal.valueOf(36));
    }

    @Test
    void constructor_whenBuildAdditionalFeesType_thenReturnAdditionalFeesType() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(b ->
            b.acceptanceFee(BigDecimal.ONE)
             .shippingFee(BigDecimal.ONE)
             .transferFee(BigDecimal.ONE)
             .onSiteControlHallmarkingFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.ONE, BigDecimal.ONE))
             .onSiteTransferFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.ONE, BigDecimal.ONE))
             .packingFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.ONE, BigDecimal.ONE))
             .complaintControlFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.ONE, BigDecimal.ONE))
             .additionalContractFee(BigDecimal.ONE)
        );
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final AdditionalFeesType additionalFeesType = factory.buildAdditionalFeesType();
        assertThat(additionalFeesType).isNotNull();
        assertThat(additionalFeesType.getAdditionalFee()).hasSize(8);
    }

    @Test
    void constructor_whenEmptyBuildAdditionalFeesType_thenReturnEmptyAdditionalFeesType() {
        final HallmarkingBilling hallmarkingBilling = hallmarkingBillingGenerator.generate(b ->
            b.acceptanceFee(BigDecimal.ZERO)
             .shippingFee(BigDecimal.ZERO)
             .transferFee(BigDecimal.ZERO)
             .onSiteControlHallmarkingFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.ZERO, BigDecimal.ZERO))
             .onSiteTransferFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.ZERO, BigDecimal.ZERO))
             .packingFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.ZERO, BigDecimal.ZERO))
             .complaintControlFee(new HallmarkingBilling.HourlyRatePrice(BigDecimal.ZERO, BigDecimal.ZERO))
             .additionalContractFee(BigDecimal.ZERO)
        );
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                hallmarkingBilling,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final AdditionalFeesType additionalFeesType = factory.buildAdditionalFeesType();
        assertThat(additionalFeesType).isNull();
    }
}
