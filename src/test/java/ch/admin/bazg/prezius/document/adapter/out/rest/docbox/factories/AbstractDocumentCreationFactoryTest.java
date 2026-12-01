package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBillingGenerator;
import ch.admin.bazg.prezius.document.external.docucom.CicdType;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.external.docucom.DocumentType;
import ch.admin.bazg.prezius.document.external.docucom.LanguageList;
import ch.admin.bazg.prezius.document.external.docucom.MetadataType;
import ch.admin.bazg.prezius.document.external.docucom.OrderType;
import ch.admin.bazg.prezius.document.external.docucom.RecipientType;
import ch.admin.bazg.prezius.document.external.docucom.SenderType;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.api.Test;

import javax.xml.datatype.XMLGregorianCalendar;
import java.time.Instant;

import static ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants.DISPATCH_TYPE;
import static ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants.OUTPUT_CHANNEL;
import static org.assertj.core.api.Assertions.assertThat;

class AbstractDocumentCreationFactoryTest {

    final HallmarkingBillingGenerator hallmarkingBillingGenerator = new HallmarkingBillingGenerator();

    @Test
    void buildDocucomType_whenBuildAndBusinessPartnerLanguageIsNull_thenReturnDocucomType() {
        // Given
        final String language = "DE";
        final HallmarkingBilling billing = hallmarkingBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate().toBuilder().correspondenceLanguage(null).build();
        final HallmarkingCostsSummaryDocumentCreationFactory factory = new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                null,
                DocucomSourceEnvironmentEnum.TEST,
                language
        );

        // When
        final DocumentType documentType = factory.buildDocumentType(businessPartner, language);
        final MetadataType metadataType = factory.buildMetadataType();
        final DocucomType docucomType = factory.buildDocucomType(metadataType, documentType);

        // Then
        assertThat(docucomType).isNotNull();
    }

    @Test
    void buildMetadataType_whenBuild_thenReturnMetadataType() {
        final AbstractDocumentCreationFactory factory = this.getFactory();
        final MetadataType metadataType = factory.buildMetadataType();
        assertThat(metadataType).isNotNull();
        assertThat(metadataType.getMessageId()).isEqualTo("TBD-MessageId");
        assertThat(metadataType.getSourceId()).isNotBlank();
        assertThat(metadataType.getSourceName()).isEqualTo("PREZIUS");
        assertThat(metadataType.getSourceEnvironment()).isNotBlank();
        assertThat(metadataType.getCreationDate()).isNotNull();
        assertThat(metadataType.getClient()).isEqualTo("BAZG");

    }

    @Test
    void buildDocumentType_whenBuild_thenReturnDocumentType() {
        final AbstractDocumentCreationFactory factory = this.getFactory();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final DocumentType documentType = factory.buildDocumentType(businessPartner, "FR");
        assertThat(documentType).isNotNull();
        assertThat(documentType.getDate()).isNotNull();
        assertThat(documentType.getDocType()).isEqualTo("APKZB");
        assertThat(documentType.getLanguage()).isEqualTo(LanguageList.FR);
        assertThat(documentType.getCicd()).isNotNull();
        assertThat(documentType.getRecipient()).isNotNull();
        assertThat(documentType.getSender()).isNotNull();
        assertThat(documentType.getLocation()).isEqualTo("Bern");
    }

    @Test
    void buildSenderType_whenBuild_thenReturnSenderType() {
        final AbstractDocumentCreationFactory factory = this.getFactory();
        final SenderType senderType = factory.buildSenderType();
        assertThat(senderType.getFirstname()).isEqualTo("TBD-Firstname");
        assertThat(senderType.getLastname()).isEqualTo("TBD-Lastname");
        assertThat(senderType.getPostalcode()).isEqualTo("TBD-Postalcode");
        assertThat(senderType.getCity()).isEqualTo("TBD-City");
        assertThat(senderType.getMainDepartement()).isEqualTo("TBD-MainDepartement");
        assertThat(senderType.getDepartement()).isEqualTo("TBD-Departement");

    }

    @Test
    void getXmlDate_whenGet_thenReturnXMLGregorianCalendar() {
        final XMLGregorianCalendar calendar = AbstractDocumentCreationFactory.getXmlDate(Instant.now());
        assertThat(calendar).isNotNull();
    }

    @Test
    void buildRecipientType_whenBuildWithPerson_thenRecipientType() {
        final AbstractDocumentCreationFactory factory = this.getFactory();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final RecipientType recipientType = factory.buildRecipientType(businessPartner);
        assertThat(recipientType).isNotNull();
        assertThat(recipientType.getName()).isEqualTo("FirstName LastName");
        assertThat(recipientType.getStreet()).isEqualTo("Street");
        assertThat(recipientType.getStreetNr()).isEqualTo("Number");
        assertThat(recipientType.getCity()).isEqualTo("City");
        assertThat(recipientType.getPostalcode()).isEqualTo("ZipCode");
        assertThat(recipientType.getCountry()).isEqualTo("Country");
        assertThat(recipientType.getFirstname()).isEqualTo("FirstName");
        assertThat(recipientType.getLastname()).isEqualTo("LastName");
        assertThat(recipientType.getEmail()).isEqualTo("email@example.com");
        assertThat(recipientType.getPhoneNumber()).isEqualTo("PhoneNumber");
        assertThat(recipientType.getGender()).isEqualTo("M");
    }

    @Test
    void buildRecipientType_whenBuildWithCompany_thenSetCompanyName() {
        final AbstractDocumentCreationFactory factory = this.getFactory();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY);
        final RecipientType recipientType = factory.buildRecipientType(businessPartner);
        assertThat(recipientType).isNotNull();
        assertThat(recipientType.getName()).isEqualTo("CompanyName");
    }

    @Test
    void buildRecipientType_whenBuildWithNoAddress_then() {
        final AbstractDocumentCreationFactory factory = this.getFactory();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.PERSON, null);
        final RecipientType recipientType = factory.buildRecipientType(businessPartner);
        assertThat(recipientType).isNotNull();
        assertThat(recipientType.getName()).isEqualTo("FirstName LastName");
        assertThat(recipientType.getStreet()).isEmpty();
        assertThat(recipientType.getStreetNr()).isEmpty();
        assertThat(recipientType.getCity()).isEmpty();
        assertThat(recipientType.getPostalcode()).isEmpty();
        assertThat(recipientType.getCountry()).isEmpty();
        assertThat(recipientType.getFirstname()).isEqualTo("FirstName");
        assertThat(recipientType.getLastname()).isEqualTo("LastName");
    }

    @Test
    void buildCicdType_whenBuild_thenReturnCiCdType() {
        final AbstractDocumentCreationFactory factory = this.getFactory();
        final CicdType cicdType = factory.buildCicdType();
        assertThat(cicdType).isNotNull();
        assertThat(cicdType.getDepartement()).isEqualTo("TBD-Departement");
        assertThat(cicdType.getOffice()).isEqualTo("TBD-Office");
        assertThat(cicdType.getSection()).isEqualTo("TBD-Section");

    }

    @Test
    void buildOrderType_whenBuild_thenReturnOrderType() {
        final AbstractDocumentCreationFactory factory = getFactory();
        final OrderType orderType = factory.buildOrderType();
        assertThat(orderType).isNotNull();
        assertThat(orderType.getDispatchType()).isEqualTo(DISPATCH_TYPE);
        assertThat(orderType.getOutputChannel()).isEqualTo(OUTPUT_CHANNEL);
    }

    private AbstractDocumentCreationFactory getFactory() {
        final HallmarkingBilling billing = hallmarkingBillingGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final BusinessPartner intermediaryBusinessPartner = BusinessPartnerGenerator.generate();
        return new HallmarkingCostsSummaryDocumentCreationFactory(
                PreziusDocumentTypeEnum.APKZB,
                billing,
                businessPartner,
                intermediaryBusinessPartner,
                DocucomSourceEnvironmentEnum.TEST,
                "DE"
        );

    }

}
