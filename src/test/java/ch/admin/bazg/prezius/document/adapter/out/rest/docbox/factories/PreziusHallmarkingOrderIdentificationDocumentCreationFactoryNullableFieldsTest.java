package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrderGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingPosition;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingPositionGenerator;
import ch.admin.bazg.prezius.document.exceptions.DocumentException;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.external.docucom.HallmarkingOrderType;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import ch.admin.bazg.prezius.document.services.DocumentUtils;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

class PreziusHallmarkingOrderIdentificationDocumentCreationFactoryNullableFieldsTest {

    private final HallmarkingOrderGenerator hallmarkingOrderGenerator = new HallmarkingOrderGenerator();
    private final HallmarkingPositionGenerator hallmarkingPositionGenerator = new HallmarkingPositionGenerator();

    @Test
    void createDocucomType_whenAllNullableStringsAreNull_thenXmlMarshallingSucceeds() {
        // Arrange: Create a HallmarkingPosition with null clientReference and tool
        final HallmarkingPosition positionWithNulls = hallmarkingPositionGenerator.generate(
                builder -> builder.clientReference(null).tool(null)
        );

        final HallmarkingOrder orderWithNullableFields = hallmarkingOrderGenerator.generate(
                builder -> builder
                        .positions(List.of(positionWithNulls))
                        .intermediaryBusinessPartnerId(null)
        );

        // Create BusinessPartner with null strings
        final BusinessPartner.Person personWithNullNames = new BusinessPartner.Person(null, null);
        final BusinessPartner businessPartnerWithNulls = BusinessPartner.builder()
                .id("BP-001")
                .businessPartnerType(BusinessPartner.BusinessPartnerType.PERSON)
                .person(personWithNullNames)
                .company(null)
                .address(createDefaultAddress())
                .phoneNumber(null)
                .phoneNumberCountryCode(null)
                .email(null)
                .correspondenceLanguage("DE")
                .taxNumber(null)
                .segmentation(null)
                .deleted(false)
                .build();

        final PreziusHallmarkingOrderIdentificationDocumentCreationFactory factory = 
                new PreziusHallmarkingOrderIdentificationDocumentCreationFactory(
                        PreziusDocumentTypeEnum.APBGB,
                        orderWithNullableFields,
                        businessPartnerWithNulls,
                        null,  // intermediaryBusinessPartner is null
                        DocucomSourceEnvironmentEnum.TEST,
                        "DE"
                );

        // Act & Assert: Verify that DocucomType can be created and marshalled to XML without exceptions
        final DocucomType docucomType = factory.createDocucomType();
        
        assertThat(docucomType).isNotNull();
        assertThat(docucomType.getMetadata()).isNotNull();
        assertThat(docucomType.getOrder()).isNotNull();
        assertThat(docucomType.getOrder().getDocument().getTopics()).isNotNull();
        assertThat(docucomType.getOrder().getDocument().getTopics().getPrezius()).isNotNull();
        assertThat(docucomType.getOrder().getDocument().getTopics().getPrezius().getIdentification()).isNotNull();
        assertThat(docucomType.getOrder().getDocument().getTopics().getPrezius().getIdentification().getHallmarkingOrder()).hasSize(1);

        final HallmarkingOrderType hallmarkingOrderType = 
                docucomType.getOrder().getDocument().getTopics().getPrezius().getIdentification().getHallmarkingOrder().get(0);
        
        // Verify that null values were replaced with empty strings
        assertThat(hallmarkingOrderType.getClientReference()).isEqualTo("");
        assertThat(hallmarkingOrderType.getTool()).isEqualTo("");
        assertThat(hallmarkingOrderType.getClient()).isEqualTo("");
        assertThat(hallmarkingOrderType.getAuthorisedMandator()).isEqualTo("");

        // Verify that XML marshalling succeeds without exceptions
        assertThatNoException().isThrownBy(() -> DocumentUtils.createXML(docucomType));
    }

    @Test
    void createDocucomType_whenCompanyBusinessPartnerWithNullName_thenXmlMarshallingSucceeds() {
        // Arrange: Create a HallmarkingPosition with nullable fields set to null
        final HallmarkingPosition position = hallmarkingPositionGenerator.generate(
                builder -> builder.clientReference(null).tool(null)
        );

        final HallmarkingOrder order = hallmarkingOrderGenerator.generate(
                builder -> builder
                        .positions(List.of(position))
                        .intermediaryBusinessPartnerId(null)
        );

        // Create Company BusinessPartner with null name
        final BusinessPartner.Company companyWithNullName = new BusinessPartner.Company(null, null, null);
        final BusinessPartner companyBusinessPartner = BusinessPartner.builder()
                .id("BP-002")
                .businessPartnerType(BusinessPartner.BusinessPartnerType.COMPANY)
                .person(null)
                .company(companyWithNullName)
                .address(createDefaultAddress())
                .phoneNumber(null)
                .phoneNumberCountryCode(null)
                .email(null)
                .correspondenceLanguage("FR")
                .taxNumber(null)
                .segmentation(null)
                .deleted(false)
                .build();

        final PreziusHallmarkingOrderIdentificationDocumentCreationFactory factory = 
                new PreziusHallmarkingOrderIdentificationDocumentCreationFactory(
                        PreziusDocumentTypeEnum.APBGK,
                        order,
                        companyBusinessPartner,
                        null,
                        DocucomSourceEnvironmentEnum.TEST,
                        "FR"
                );

        // Act
        final DocucomType docucomType = factory.createDocucomType();

        // Assert
        assertThat(docucomType).isNotNull();
        final HallmarkingOrderType hallmarkingOrderType = 
                docucomType.getOrder().getDocument().getTopics().getPrezius().getIdentification().getHallmarkingOrder().get(0);
        
        assertThat(hallmarkingOrderType.getClient()).isEqualTo("");
        assertThat(hallmarkingOrderType.getClientReference()).isEqualTo("");
        assertThat(hallmarkingOrderType.getTool()).isEqualTo("");

        // Verify XML marshalling succeeds
        assertThatNoException().isThrownBy(() -> DocumentUtils.createXML(docucomType));
    }

    @Test
    void createDocucomType_whenMixedNullableFields_thenXmlMarshallingSucceeds() {
        // Arrange: Mix of null and non-null values
        final HallmarkingPosition position1 = hallmarkingPositionGenerator.generate(
                builder -> builder.clientReference("REF-123").tool(null)
        );

        final HallmarkingPosition position2 = hallmarkingPositionGenerator.generate(
                builder -> builder.clientReference(null).tool("TOOL-456")
        );

        final HallmarkingOrder order = hallmarkingOrderGenerator.generate(
                builder -> builder.positions(List.of(position1, position2))
        );

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();

        final PreziusHallmarkingOrderIdentificationDocumentCreationFactory factory = 
                new PreziusHallmarkingOrderIdentificationDocumentCreationFactory(
                        PreziusDocumentTypeEnum.APBGB,
                        order,
                        businessPartner,
                        intermediaryBusinessPartner,
                        DocucomSourceEnvironmentEnum.TEST,
                        "DE"
                );

        // Act
        final DocucomType docucomType = factory.createDocucomType();

        // Assert
        assertThat(docucomType).isNotNull();
        final List<HallmarkingOrderType> hallmarkingOrders = 
                docucomType.getOrder().getDocument().getTopics().getPrezius().getIdentification().getHallmarkingOrder();
        
        assertThat(hallmarkingOrders).hasSize(2);
        
        // Position 1: clientReference is non-null, tool is null
        assertThat(hallmarkingOrders.get(0).getClientReference()).isEqualTo("REF-123");
        assertThat(hallmarkingOrders.get(0).getTool()).isEqualTo("");
        
        // Position 2: clientReference is null, tool is non-null
        assertThat(hallmarkingOrders.get(1).getClientReference()).isEqualTo("");
        assertThat(hallmarkingOrders.get(1).getTool()).isEqualTo("TOOL-456");

        // Verify XML marshalling succeeds
        assertThatNoException().isThrownBy(() -> DocumentUtils.createXML(docucomType));
    }

    @Test
    void getBase64EncodedRawDocument_whenAllNullableFieldsAreNull_thenSucceeds() throws DocumentException {
        // Arrange
        final HallmarkingPosition positionWithNulls = hallmarkingPositionGenerator.generate(
                builder -> builder.clientReference(null).tool(null)
        );

        final HallmarkingOrder order = hallmarkingOrderGenerator.generate(
                builder -> builder
                        .positions(List.of(positionWithNulls))
                        .intermediaryBusinessPartnerId(null)
        );

        final BusinessPartner businessPartnerWithNulls = BusinessPartner.builder()
                .id("BP-999")
                .businessPartnerType(BusinessPartner.BusinessPartnerType.PERSON)
                .person(new BusinessPartner.Person(null, null))
                .company(null)
                .address(createDefaultAddress())
                .correspondenceLanguage("DE")
                .build();

        final PreziusHallmarkingOrderIdentificationDocumentCreationFactory factory = 
                new PreziusHallmarkingOrderIdentificationDocumentCreationFactory(
                        PreziusDocumentTypeEnum.APBGB,
                        order,
                        businessPartnerWithNulls,
                        null,
                        DocucomSourceEnvironmentEnum.TEST,
                        "DE"
                );

        // Act & Assert: This should not throw an exception
        final DocucomType docucomType = factory.createDocucomType();
        final String base64EncodedDocument = DocumentUtils.getBase64EncodedRawDocument(docucomType);
        
        assertThat(base64EncodedDocument).isNotNull();
        assertThat(base64EncodedDocument).isNotEmpty();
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
