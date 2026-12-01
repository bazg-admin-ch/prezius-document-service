package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrderGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPositionGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.exceptions.DocumentException;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisPositionType;
import ch.admin.bazg.prezius.document.external.docucom.AnalysisType;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import ch.admin.bazg.prezius.document.services.DocumentUtils;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

class PreziusAnalysisOrderIdentificationDocumentCreationFactoryNullableFieldsTest {

    private final AnalysisOrderGenerator analysisOrderGenerator = new AnalysisOrderGenerator();
    private final AnalysisPositionGenerator analysisPositionGenerator = new AnalysisPositionGenerator();

    @Test
    void createDocucomType_whenClientReferenceIsNull_thenXmlMarshallingSucceeds() {
        final AnalysisOrder orderWithNullClientReference = analysisOrderGenerator.generate(
                builder -> builder.clientReference(null)
        );

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();

        final PreziusAnalysisOrderIdentificationDocumentCreationFactory factory =
                new PreziusAnalysisOrderIdentificationDocumentCreationFactory(
                        PreziusDocumentTypeEnum.ANBGB,
                        orderWithNullClientReference,
                        businessPartner,
                        null,
                        DocucomSourceEnvironmentEnum.TEST,
                        "DE"
                );

        final DocucomType docucomType = factory.createDocucomType();

        assertThat(docucomType).isNotNull();
        final AnalysisType analysisType = docucomType.getOrder().getDocument().getTopics().getPrezius()
                .getIdentification().getAnalysis().getFirst();

        assertThat(analysisType.getClientReference()).isEqualTo("");

        final List<AnalysisPositionType> positions = analysisType.getAnalysisPositions().getAnalysisPosition();
        assertThat(positions).isNotEmpty();
        positions.forEach(pos -> assertThat(pos.getClientReference()).isEqualTo(""));

        assertThatNoException().isThrownBy(() -> DocumentUtils.createXML(docucomType));
    }

    @Test
    void createDocucomType_whenClientReferenceIsNotNull_thenOriginalValueIsPreserved() {
        final AnalysisOrder orderWithClientReference = analysisOrderGenerator.generate(
                builder -> builder.clientReference("REF-ABC-123")
        );

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();

        final PreziusAnalysisOrderIdentificationDocumentCreationFactory factory =
                new PreziusAnalysisOrderIdentificationDocumentCreationFactory(
                        PreziusDocumentTypeEnum.ANBGB,
                        orderWithClientReference,
                        businessPartner,
                        null,
                        DocucomSourceEnvironmentEnum.TEST,
                        "DE"
                );

        final DocucomType docucomType = factory.createDocucomType();

        final AnalysisType analysisType = docucomType.getOrder().getDocument().getTopics().getPrezius()
                .getIdentification().getAnalysis().getFirst();

        assertThat(analysisType.getClientReference()).isEqualTo("REF-ABC-123");

        final List<AnalysisPositionType> positions = analysisType.getAnalysisPositions().getAnalysisPosition();
        assertThat(positions).isNotEmpty();
        positions.forEach(pos -> assertThat(pos.getClientReference()).isEqualTo("REF-ABC-123"));

        assertThatNoException().isThrownBy(() -> DocumentUtils.createXML(docucomType));
    }

    @Test
    void createDocucomType_whenClientReferenceIsNullAndPersonBusinessPartnerHasNullNames_thenXmlMarshallingSucceeds() {
        final AnalysisOrder orderWithNullClientReference = analysisOrderGenerator.generate(
                builder -> builder
                        .clientReference(null)
                        .intermediaryBusinessPartnerId(null)
        );

        final BusinessPartner.Person personWithNullNames = new BusinessPartner.Person(null, null);
        final BusinessPartner businessPartnerWithNulls = BusinessPartner.builder()
                .id("BP-001")
                .businessPartnerType(BusinessPartner.BusinessPartnerType.PERSON)
                .person(personWithNullNames)
                .company(null)
                .address(createDefaultAddress())
                .correspondenceLanguage("DE")
                .deleted(false)
                .build();

        final PreziusAnalysisOrderIdentificationDocumentCreationFactory factory =
                new PreziusAnalysisOrderIdentificationDocumentCreationFactory(
                        PreziusDocumentTypeEnum.ANBGB,
                        orderWithNullClientReference,
                        businessPartnerWithNulls,
                        null,
                        DocucomSourceEnvironmentEnum.TEST,
                        "DE"
                );

        final DocucomType docucomType = factory.createDocucomType();

        assertThat(docucomType).isNotNull();
        final AnalysisType analysisType = docucomType.getOrder().getDocument().getTopics().getPrezius()
                .getIdentification().getAnalysis().getFirst();

        assertThat(analysisType.getClientReference()).isEqualTo("");
        assertThat(analysisType.getClient()).isEqualTo("");
        assertThat(analysisType.getAuthorisedMandator()).isEqualTo("");

        assertThatNoException().isThrownBy(() -> DocumentUtils.createXML(docucomType));
    }

    @Test
    void getBase64EncodedRawDocument_whenClientReferenceIsNull_thenSucceeds() throws DocumentException {
        final AnalysisOrder orderWithNullClientReference = analysisOrderGenerator.generate(
                builder -> builder
                        .clientReference(null)
                        .positions(List.of(analysisPositionGenerator.generate(), analysisPositionGenerator.generate()))
        );

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();

        final PreziusAnalysisOrderIdentificationDocumentCreationFactory factory =
                new PreziusAnalysisOrderIdentificationDocumentCreationFactory(
                        PreziusDocumentTypeEnum.ANBGK,
                        orderWithNullClientReference,
                        businessPartner,
                        intermediaryBusinessPartner,
                        DocucomSourceEnvironmentEnum.TEST,
                        "DE"
                );

        final DocucomType docucomType = factory.createDocucomType();
        final String base64EncodedDocument = DocumentUtils.getBase64EncodedRawDocument(docucomType);

        assertThat(base64EncodedDocument).isNotNull().isNotEmpty();
    }

    private BusinessPartner.Address createDefaultAddress() {
        return new BusinessPartner.Address(
                "Street",
                "1",
                "12345",
                "City",
                "Region",
                "CH",
                null,
                "POSTAL",
                null
        );
    }
}
