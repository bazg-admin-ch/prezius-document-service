package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrderGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingPositionGenerator;
import ch.admin.bazg.prezius.document.external.docucom.HallmarkingOrderType;
import ch.admin.bazg.prezius.document.external.docucom.IdentificationType;
import ch.admin.bazg.prezius.document.external.docucom.PreziusType;
import ch.admin.bazg.prezius.document.external.docucom.TopicsType;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PreziusHallmarkingOrderIdentificationDocumentCreationFactoryTest {

    final HallmarkingOrderGenerator hallmarkingOrderGenerator = new HallmarkingOrderGenerator();
    final HallmarkingPositionGenerator hallmarkingPositionGenerator = new HallmarkingPositionGenerator();

    @ParameterizedTest
    @CsvSource({"APKZB", "APKZK", "ANBGB", "ANBGK", "PLRGK"})
    void constructor_whenAPKZBPreziusDocumentType_thenThrowException(PreziusDocumentTypeEnum preziusDocumentTypeEnum) {
        final HallmarkingOrder hallmarkingOrder = hallmarkingOrderGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();
        assertThrows(IllegalArgumentException.class, () -> new PreziusHallmarkingOrderIdentificationDocumentCreationFactory(
                preziusDocumentTypeEnum,
                hallmarkingOrder,
                businessPartner,
                intermediaryBusinessPartner,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        ));
    }

    @Test
    void constructor_whenAPKZKPreziusDocumentType_thenThrowException() {
        final HallmarkingOrder hallmarkingOrder = hallmarkingOrderGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();

        assertThrows(IllegalArgumentException.class, () -> new PreziusHallmarkingOrderIdentificationDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZK,
                hallmarkingOrder,
                businessPartner,
                intermediaryBusinessPartner,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        ));
    }

    @ParameterizedTest
    @CsvSource({"APBGB", "APBGK"})
    void buildTopicsType_whenBuild_thenReturnTopicsType(final PreziusDocumentTypeEnum preziusDocumentTypeEnum) {
        final HallmarkingOrder hallmarkingOrder = hallmarkingOrderGenerator.generate(
                orderDto1 -> orderDto1.positions(List.of(hallmarkingPositionGenerator.generate(), hallmarkingPositionGenerator.generate())));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();

        final PreziusHallmarkingOrderIdentificationDocumentCreationFactory factory = new PreziusHallmarkingOrderIdentificationDocumentCreationFactory(
                preziusDocumentTypeEnum,
                hallmarkingOrder,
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
        assertThat(identificationType.getHallmarkingOrder()).hasSize(2);
        final HallmarkingOrderType hallmarkingOrderType = identificationType.getHallmarkingOrder().getFirst();
        assertThat(hallmarkingOrderType.getBusinessId()).isEqualTo(hallmarkingOrder.orderBusinessId());
        assertThat(hallmarkingOrderType.getOffice()).isEqualTo("Zentralamt");
        assertThat(hallmarkingOrderType.getClient()).isEqualTo("FirstName LastName");
        assertThat(hallmarkingOrderType.getAuthorisedMandator()).isEqualTo("FirstName LastName");
        assertThat(hallmarkingOrderType.getPositionCount()).isEqualTo(String.valueOf(hallmarkingOrder.positions().size()));
        assertThat(hallmarkingOrderType.getBatchCount()).isEqualTo(String.valueOf(hallmarkingOrder.positions().getFirst().batchCount()));
        assertThat(hallmarkingOrderType.getPieceCount()).isEqualTo(String.valueOf(hallmarkingOrder.positions().getFirst().pieceCount()));
        assertThat(hallmarkingOrderType.getClientReference()).isEqualTo(hallmarkingOrder.positions().getFirst().clientReference());
        assertThat(hallmarkingOrderType.getCertifiedMaterial()).isEqualTo("Zertifiziertes Material");
        assertThat(hallmarkingOrderType.getHallmarking()).isEqualTo("durch Kunde am Domizil");
        assertThat(hallmarkingOrderType.getGoodsType()).isEqualTo("Andere Waren");
        assertThat(hallmarkingOrderType.getInternationalPunching()).isEqualTo("Punze CH / Punze HMC");
        assertThat(hallmarkingOrderType.getHallmarkingMethod()).isEqualTo("Laser");
        assertThat(hallmarkingOrderType.getMetals()).isEqualTo("Ag Au ");
        assertThat(hallmarkingOrderType.getTool()).isEqualTo(hallmarkingOrder.positions().getFirst().tool());
    }
}
