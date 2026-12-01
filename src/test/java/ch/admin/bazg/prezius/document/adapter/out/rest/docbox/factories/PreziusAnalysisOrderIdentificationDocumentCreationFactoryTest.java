package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisOption;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrderGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPositionGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisType;
import ch.admin.bazg.prezius.document.external.docucom.IdentificationType;
import ch.admin.bazg.prezius.document.external.docucom.PreziusType;
import ch.admin.bazg.prezius.document.external.docucom.TopicsType;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType.CONFORMITY_EVALUATION;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PreziusAnalysisOrderIdentificationDocumentCreationFactoryTest {

    final AnalysisOrderGenerator analysisOrderGenerator = new AnalysisOrderGenerator();
    final AnalysisPositionGenerator analysisPositionGenerator = new AnalysisPositionGenerator();

    @ParameterizedTest
    @CsvSource({"APKZB", "APKZK", "APBGB", "APBGK", "PLRGK"})
    void constructor_whenWrongDocTypePreziusDocumentType_thenThrowException(PreziusDocumentTypeEnum preziusDocumentTypeEnum) {
        final AnalysisOrder analysisOrder = analysisOrderGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermerdiaryBusinessPartner = BusinessPartnerGenerator.generate();
        assertThrows(IllegalArgumentException.class, () -> new PreziusAnalysisOrderIdentificationDocumentCreationFactory(
                preziusDocumentTypeEnum,
                analysisOrder,
                businessPartner,
                intermerdiaryBusinessPartner,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        ));
    }

    @ParameterizedTest
    @CsvSource({"ANBGB", "ANBGK"})
    void buildTopicsType_whenBuildAndWhenIntermediaryBPIsNull_thenReturnTopicsType(PreziusDocumentTypeEnum preziusDocumentTypeEnum) {
        final AnalysisOrder analysisOrder = analysisOrderGenerator.generate(
                analysisOrderBuilder -> analysisOrderBuilder
                        .positions(List.of(analysisPositionGenerator.generate(), analysisPositionGenerator.generate()))
                        .analysisType(CONFORMITY_EVALUATION)
                        .au(true)
                        .ag(true)
                        .pt(false)
                        .pd(false)
                        .analysisOption(AnalysisOption.CONTAMINATED_SOLUTION)
                        .clientReference("test riferimento cliente 003")
                                                                           );
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY);
        final PreziusAnalysisOrderIdentificationDocumentCreationFactory factory = new PreziusAnalysisOrderIdentificationDocumentCreationFactory(
                preziusDocumentTypeEnum,
                analysisOrder,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );

        final TopicsType topicsType = factory.buildTopicsType();
        assertThat(topicsType).isNotNull();
        assertThat(topicsType.getPrezius()).isNotNull();
        final PreziusType preziusType = topicsType.getPrezius();
        assertThat(preziusType.getIdentification()).isNotNull();
        final IdentificationType identificationType = preziusType.getIdentification();
        assertThat(identificationType.getAnalysis()).hasSize(1);
        final AnalysisType analysisType = identificationType.getAnalysis().getFirst();
        assertThat(analysisType.getBusinessId()).isEqualTo(analysisOrder.orderBusinessId());
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition()).hasSize(2);
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getFirst().getPositionNumber()).isEqualTo(
                String.valueOf(analysisOrder.positions().getFirst().number()));
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getFirst().getDescription()).isEqualTo(analysisOrder.positions().getFirst().description());
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getFirst().getAnalysisType()).isEqualTo("Konformitätsbewertung");
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getFirst().getPreciousMetals()).isEqualTo("Au Ag");
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getFirst().getAnalysisOptions()).isEqualTo("Verunreinigte Lösung / Salz");
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getFirst().getClientReference()).isEqualTo("test riferimento cliente 003");
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getFirst().getAnalysisBililngPos()).isEmpty();
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getLast().getPositionNumber()).isEqualTo(String.valueOf(analysisOrder.positions().getLast().number()));
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getLast().getDescription()).isEqualTo(analysisOrder.positions().getLast().description());
        assert businessPartner.company() != null;
        assertThat(analysisType.getClient()).isEqualTo(businessPartner.company().name());
        assertThat(analysisType.getOffice()).isEqualTo("Zentralamt");
        assertThat(analysisType.getType()).isEqualTo("Konformitätsbewertung");
        assertThat(analysisType.getClientReference()).isEqualTo(analysisOrder.clientReference());
        assertThat(analysisType.getPreciousMetals()).isEqualTo("Au Ag");
        assertThat(analysisType.getAuthorisedMandator()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"ANBGB", "ANBGK"})
    void buildTopicsType_whenBuildAndWhenIntermediaryBPIsPresent_thenReturnTopicsType(PreziusDocumentTypeEnum preziusDocumentTypeEnum) {
        final AnalysisOrder analysisOrder = analysisOrderGenerator.generate(
                analysisOrderBuilder -> analysisOrderBuilder.positions(List.of(analysisPositionGenerator.generate(), analysisPositionGenerator.generate())));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY);
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY);
        final PreziusAnalysisOrderIdentificationDocumentCreationFactory factory = new PreziusAnalysisOrderIdentificationDocumentCreationFactory(
                preziusDocumentTypeEnum,
                analysisOrder,
                businessPartner,
                intermediaryBusinessPartner,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );

        final TopicsType topicsType = factory.buildTopicsType();
        assertThat(topicsType).isNotNull();
        assertThat(topicsType.getPrezius()).isNotNull();
        final PreziusType preziusType = topicsType.getPrezius();
        assertThat(preziusType.getIdentification()).isNotNull();
        final IdentificationType identificationType = preziusType.getIdentification();
        assertThat(identificationType.getAnalysis()).hasSize(1);
        final AnalysisType analysisType = identificationType.getAnalysis().getFirst();
        assertThat(analysisType.getBusinessId()).isEqualTo(analysisOrder.orderBusinessId());
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition()).hasSize(2);
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getFirst().getPositionNumber()).isEqualTo(
                String.valueOf(analysisOrder.positions().getFirst().number()));
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getFirst().getDescription()).isEqualTo(analysisOrder.positions().getFirst().description());
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getLast().getPositionNumber()).isEqualTo(String.valueOf(analysisOrder.positions().getLast().number()));
        assertThat(analysisType.getAnalysisPositions().getAnalysisPosition().getLast().getDescription()).isEqualTo(analysisOrder.positions().getLast().description());
        assert businessPartner.company() != null;
        assertThat(analysisType.getClient()).isEqualTo(businessPartner.company().name());
        assertThat(analysisType.getOffice()).isEqualTo("Zentralamt");
        assertThat(analysisType.getType()).isEqualTo("Konformitätsbewertung");
        assertThat(analysisType.getClientReference()).isEqualTo(analysisOrder.clientReference());
        assertThat(analysisType.getPreciousMetals()).isEqualTo("Au Ag");
        assert intermediaryBusinessPartner.company() != null;
        assertThat(analysisType.getAuthorisedMandator()).isEqualTo(intermediaryBusinessPartner.company().name());
    }
}
