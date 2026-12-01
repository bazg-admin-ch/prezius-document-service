package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisOption;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBillingGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBillingPositionGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.external.docucom.AdditionalFeeType;
import ch.admin.bazg.prezius.document.external.docucom.AdditionalFeesType;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisPositionType;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisPositionsType;
import ch.admin.bazg.prezius.document.external.docucom.CostsSummaryType;
import ch.admin.bazg.prezius.document.external.docucom.PreziusType;
import ch.admin.bazg.prezius.document.external.docucom.TopicsType;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnalysisCostsSummaryDocumentCreationFactoryTest {

    final AnalysisBillingGenerator billingGenerator = new AnalysisBillingGenerator();
    final AnalysisBillingPositionGenerator billingPositionGenerator = new AnalysisBillingPositionGenerator();

    @Test
    void constructor_whenAPBGBPreziusDocumentType_thenThrowException() {
        final var billing = billingGenerator.generate();
        final var businessPartner = BusinessPartnerGenerator.generate();
        assertThrows(IllegalArgumentException.class, () -> new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APBGB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        ));
    }

    @Test
    void constructor_whenAPBGKPreziusDocumentType_thenThrowException() {
        final var billing = billingGenerator.generate();
        final var businessPartner = BusinessPartnerGenerator.generate();
        assertThrows(IllegalArgumentException.class, () -> new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APBGK,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        ));
    }

    @Test
    void buildPreziusType_whenBuild_thenReturnPreziusType() {
        final var billing = billingGenerator.generate();
        final var businessPartner = BusinessPartnerGenerator.generate();
        final var intermediaryBusinessPartner = BusinessPartnerGenerator.generate();
        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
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
        final var billing = billingGenerator.generate();
        final var businessPartner = BusinessPartnerGenerator.generate();
        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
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
    void buildAnalysisPositionsType_whenBuild_thenReturnAnalysisPositionsType() {
        final var billingPosition = billingPositionGenerator.generate();
        final var billing = billingGenerator.generate(b -> b.billingPositions(List.of(billingPosition)));
        final var businessPartner = BusinessPartnerGenerator.generate();
        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final var analysisPositionsType = factory.buildAnalysisPositionTypeList();
        assertThat(analysisPositionsType).isNotNull().hasSize(1);
    }

    @Test
    void buildAnalysisPositionsType__whenBuildWithNoBillingPosition_thenReturnAnalysisPositionsTypeWithoutAnalysisPosition() {
        final var billing = billingGenerator.generate(b -> b.billingPositions(List.of()));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final AnalysisPositionsType analysisPositionsType = factory.buildAnalysisPositionsType();
        assertThat(analysisPositionsType).isNotNull();
        assertThat(analysisPositionsType.getAnalysisPosition()).isEmpty();
    }

    @Test
    void buildAnalysisPositionTypeList_whenBuildWithDefaultGenerator_thenReturnListOfAnalysisPositionType() {
        final var billingPosition = billingPositionGenerator.generate();
        final var billing = billingGenerator.generate(b -> b
                .analysisOption(AnalysisOption.CLEAN_SOLUTION)
                .billingPositions(List.of(billingPosition)));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final List<AnalysisPositionType> pricingPositionTypes = factory.buildAnalysisPositionTypeList();
        assertThat(pricingPositionTypes).hasSize(1);
        final AnalysisPositionType type = pricingPositionTypes.getFirst();
        assertThat(type.getPositionNumber()).isEqualTo(String.valueOf(billingPosition.positionNumber()));
        assertThat(type.getAnalysisType()).isEqualTo("Bestimmung auf Schmelzprodukt");
        assertThat(type.getAnalysisOptions()).isEqualTo("Saubere Lösung / Salz");
        assertThat(type.getPreciousMetals()).isEqualTo("Au Ag");
        assertThat(type.getClientReference()).isNotEmpty();
        assertThat(type.getAnalysisBililngPos()).isEqualTo(String.valueOf(billingPosition.price()));
    }

    @Test
    void buildAnalysisPositionTypeList_whenBuildWithNoTypeAndOption_thenReturnEmptyTranslations() {
        final var billingPosition = billingPositionGenerator.generate();
        final var billing = billingGenerator.generate(b -> b
                .analysisOption(null)
                .billingPositions(List.of(billingPosition)));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final List<AnalysisPositionType> pricingPositionTypes = factory.buildAnalysisPositionTypeList();
        assertThat(pricingPositionTypes).hasSize(1);
        final AnalysisPositionType type = pricingPositionTypes.getFirst();
        assertThat(type.getPositionNumber()).isEqualTo(String.valueOf(billingPosition.positionNumber()));
        assertThat(type.getAnalysisType()).isEqualTo("Bestimmung auf Schmelzprodukt");
        assertThat(type.getAnalysisOptions()).isEqualTo("-");
    }

    @SuppressWarnings("java:S5961")
    @Test
    void buildAdditionalFeeTypeList_whenBuildWithEveryAdditionalFeeType_thenReturnListWithAdditionalFeeType() {
        final var billingPackingFee = new AnalysisBilling.HourlyPriceRate(new BigDecimal("12.5"), new BigDecimal("0.25"));
        final var billing = billingGenerator.generate(b -> b
                .packingFee(billingPackingFee)
                .shippingFee(new BigDecimal("10.20")));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final List<AdditionalFeeType> additionalFeeTypes = factory.buildAdditionalFeeTypeList();
        assertThat(additionalFeeTypes).hasSize(2);
        // Packing fee
        final AdditionalFeeType packingFee = additionalFeeTypes.get(0);
        assertThat(packingFee.getDesignation()).isEqualTo("Ein-/Auspackenkosten (mehrwertsteuerpflichtig*)");
        assertThat(packingFee.getQuantity()).isEqualTo(String.valueOf(billing.packingFee().hours()));
        assertThat(packingFee.getFeeUnit()).isEqualTo(PreziusBillingConstants.PACKING_FEE_HOURLY_RATE.toString());
        assertThat(packingFee.getFeePosition()).isEqualTo(String.valueOf(billing.packingFee().totalPrice()));
        // Shipping fee
        final AdditionalFeeType shippingFee = additionalFeeTypes.get(1);
        assertThat(shippingFee.getDesignation()).isEqualTo("Versandkosten (Post)");
        assertThat(shippingFee.getQuantity()).isEqualTo("1");
        assertThat(shippingFee.getFeeUnit()).isEqualTo(String.valueOf(billing.shippingFee()));
        assertThat(shippingFee.getFeePosition()).isEqualTo(String.valueOf(billing.shippingFee()));
    }

    @Test
    void buildCostsSummaryType_whenBuild_thenReturnCostSummeryType() {
        final var billing = billingGenerator.generate(billingBuilder -> billingBuilder.office(ControlOffice.ZEMK));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final AnalysisCostsSummaryDocumentCreationFactory factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final CostsSummaryType costsSummaryType = factory.buildCostsSummaryType();
        assertThat(costsSummaryType).isNotNull();
        assertThat(costsSummaryType.getBusinessId()).isEqualTo(billing.orderBusinessId());
        assertThat(costsSummaryType.getClient()).isEqualTo("FirstName LastName");
        assertThat(costsSummaryType.getOffice()).isEqualTo("Zentralamt");
        assertThat(costsSummaryType.getAnalysisPositions()).isNotNull();
        assertThat(costsSummaryType.getPricingPositions().getPricingPosition()).isEmpty();
        assertThat(costsSummaryType.getHallmarkingTotalCost()).isEmpty();
        assertThat(costsSummaryType.getAnalysisTotal()).isNotNull();
        assertThat(costsSummaryType.getAdditionalFees()).isNotNull();
        assertThat(costsSummaryType.getOtherTotalCost()).isNotNull();
        assertThat(costsSummaryType.getGrandTotalCostNoVAT()).isEqualTo(billing.totalCostNoVat().toString());
        assertThat(costsSummaryType.getGrandTotalSubjectToVAT()).isEqualTo(billing.vat().vatSubjectAmount().toString());
        assertThat(costsSummaryType.getGrandTotalCostVAT()).isEqualTo(billing.vat().vatAmount().toString());
        assertThat(costsSummaryType.getGrandTotal()).isEqualTo(billing.totalCostWithVat().toString());
        assertThat(costsSummaryType.getVATRate()).isEqualTo(billing.vat().vatPercent().toString());
    }

    @Test
    void buildCostsSummaryType_whenBuildWithIntermediaryBusinessPartner_thenReturnCostSummeryTypeWithAuthorizedMandator() {
        final var billing = billingGenerator.generate(billingBuilder -> billingBuilder.office(ControlOffice.ZEMK));
        final var businessPartner = BusinessPartnerGenerator.generate();
        final var intermediaryBusinesssPartner = BusinessPartnerGenerator.generate();
        final AnalysisCostsSummaryDocumentCreationFactory factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                intermediaryBusinesssPartner,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final CostsSummaryType costsSummaryType = factory.buildCostsSummaryType();
        assertThat(costsSummaryType).isNotNull();
        assertThat(costsSummaryType.getBusinessId()).isEqualTo(billing.orderBusinessId());
        assertThat(costsSummaryType.getClient()).isEqualTo("FirstName LastName");
        assertThat(costsSummaryType.getAuthorisedMandator()).isEqualTo("FirstName LastName");
        assertThat(costsSummaryType.getOffice()).isEqualTo("Zentralamt");
        assertThat(costsSummaryType.getAnalysisPositions()).isNotNull();
        assertThat(costsSummaryType.getPricingPositions().getPricingPosition()).isEmpty();
        assertThat(costsSummaryType.getHallmarkingTotalCost()).isEmpty();
        assertThat(costsSummaryType.getAnalysisTotal()).isNotNull();
        assertThat(costsSummaryType.getAdditionalFees()).isNotNull();
        assertThat(costsSummaryType.getOtherTotalCost()).isNotNull();
        assertThat(costsSummaryType.getGrandTotalCostNoVAT()).isEqualTo(billing.totalCostNoVat().toString());
        assertThat(costsSummaryType.getGrandTotalSubjectToVAT()).isEqualTo(billing.vat().vatSubjectAmount().toString());
        assertThat(costsSummaryType.getGrandTotalCostVAT()).isEqualTo(billing.vat().vatAmount().toString());
        assertThat(costsSummaryType.getGrandTotal()).isEqualTo(billing.totalCostWithVat().toString());
        assertThat(costsSummaryType.getVATRate()).isEqualTo(billing.vat().vatPercent().toString());
    }

    @Test
    void constructor_whenBillingPosition_thenGetTotalHallmarkingFee() {
        final var billingPosition = billingPositionGenerator.generate(b -> b.price(BigDecimal.valueOf(2)));
        final var billingPosition2 = billingPositionGenerator.generate(b -> b.price(BigDecimal.valueOf(3)));
        final var billing = billingGenerator.generate(b -> b.billingPositions(List.of(billingPosition, billingPosition2)));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final AnalysisCostsSummaryDocumentCreationFactory factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        assertThat(factory.getTotalAnalysisFee()).isEqualTo(BigDecimal.valueOf(5));
    }

    @Test
    void constructor_whenBilling_thenReturnTotalOtherFee() {
        final var billing = billingGenerator.generate(b -> b
                .packingFee(new AnalysisBilling.HourlyPriceRate(new BigDecimal("4"), new BigDecimal("0.25")))
                .shippingFee(new BigDecimal("6")));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        assertThat(factory.getTotalOtherFee()).isEqualTo(BigDecimal.valueOf(10));
    }

    @Test
    void constructor_whenBuildAdditionalFeesType_thenReturnAdditionalFeesType() {
        final var billing = billingGenerator.generate(b -> b
                .packingFee(new AnalysisBilling.HourlyPriceRate(new BigDecimal("1"), new BigDecimal("1")))
                .shippingFee(new BigDecimal("1")));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final AdditionalFeesType additionalFeesType = factory.buildAdditionalFeesType();
        assertThat(additionalFeesType).isNotNull();
        assertThat(additionalFeesType.getAdditionalFee()).hasSize(2);
    }

    @Test
    void constructor_whenEmptyBuildAdditionalFeesType_thenReturnEmptyAdditionalFeesType() {
        final var billing = billingGenerator.generate(b -> b
                .packingFee(new AnalysisBilling.HourlyPriceRate(new BigDecimal("0"), new BigDecimal("0")))
                .shippingFee(new BigDecimal("0")));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final var factory = new AnalysisCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );
        final AdditionalFeesType additionalFeesType = factory.buildAdditionalFeesType();
        assertThat(additionalFeesType).isNull();
    }

}

