package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationStatus;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.external.docucom.DocumentType;
import ch.admin.bazg.prezius.document.external.docucom.LanguageList;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;

class RegistrationDocumentCreationFactoryTest {

    private final RegistrationGenerator registrationGenerator = new RegistrationGenerator();

    @Test
    void buildTopicsType_whenOptionalFieldsSet_thenReturnTopicTypeWithCorrectPreziusType() {
        // given
        final var registration = registrationGenerator.generate(r -> r.status(RegistrationStatus.ACTIVE)
                                                                      .registeredOn(LocalDate.of(2024, 3, 8)));
        final var businessPartner = BusinessPartnerGenerator.generate();
        final byte[] mockedImage = new byte[]{1, 2, 3, 4, 4, 5, 6};
        final var factoryUnderTest = new RegistrationDocumentCreationFactory(
                registration,
                null,
                businessPartner,
                mockedImage,
                Locale.GERMAN,
                DocucomSourceEnvironmentEnum.REFERENCE
        );

        // when
        final var builtPreziusType = factoryUnderTest.buildTopicsType().getPrezius();

        // then
        assertThat(builtPreziusType.getRegistration()).satisfies(registrationType -> {
            assertThat(registrationType.getBusinessId()).isEqualTo(registration.businessId());
            assertThat(registrationType.getBusinessPartnerName()).isEqualTo("FirstName LastName");
            assertThat(registrationType.getBusinessPartnerAddressStreet()).isEqualTo("Street");
            assertThat(registrationType.getBusinessPartnerAddressNumber()).isEqualTo("Number");
            assertThat(registrationType.getBusinessPartnerAddressZipCode()).isEqualTo("ZipCode");
            assertThat(registrationType.getBusinessPartnerAddressCity()).isEqualTo("City");
            assertThat(registrationType.getRegisteredOn()).isEqualTo("2024-03-08");
            assertThat(registrationType.getStatus()).isEqualTo("Aktiv");
            assertThat(registrationType.getRegistrationImageBase64()).isEqualTo(mockedImage);
            assertThat(registrationType.getLinkRegistration()).isEqualTo(registration.registrationUrl());
        });
    }

    @Test
    void buildTopicsType_whenOptionalFieldsAreNotSet_thenReturnTopicTypeWithCorrectPreziusTypeOptionalFieldEmptyStrings() {
        // given
        final var registration = registrationGenerator.generate(r -> r.registeredOn(null));
        final var businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.PERSON, null);
        final var factoryUnderTest = new RegistrationDocumentCreationFactory(
                registration,
                null,
                businessPartner,
                null,
                Locale.GERMAN,
                DocucomSourceEnvironmentEnum.REFERENCE
        );

        // when
        final var builtPreziusType = factoryUnderTest.buildTopicsType().getPrezius();

        // then
        assertThat(builtPreziusType.getRegistration()).satisfies(registrationType -> {
            assertThat(registrationType.getBusinessPartnerAddressStreet()).isEmpty();
            assertThat(registrationType.getBusinessPartnerAddressZipCode()).isEmpty();
            assertThat(registrationType.getBusinessPartnerAddressCity()).isEmpty();
            assertThat(registrationType.getRegisteredOn()).isEmpty();
            assertThat(registrationType.getRegistrationImageBase64()).isNull();
        });
    }

    @Test
    void constructor_whenCalledWithUnsupportedLanguage_thenThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new RegistrationDocumentCreationFactory(
                registrationGenerator.generate(),
                null,
                BusinessPartnerGenerator.generate(),
                new byte[]{1, 2, 3, 4, 4, 5, 6},
                Locale.CHINESE,
                DocucomSourceEnvironmentEnum.REFERENCE
        ));
    }

    @Test
    void getDocTypeId_whenCalled_thenReturnTypeIPMBB() {
        final var factoryUnderTest = new RegistrationDocumentCreationFactory(
                registrationGenerator.generate(),
                null,
                BusinessPartnerGenerator.generate(),
                new byte[]{1, 2, 3, 4, 4, 5, 6},
                Locale.GERMAN,
                DocucomSourceEnvironmentEnum.REFERENCE
        );
        assertThat(factoryUnderTest.getDocTypeId()).isEqualTo(PreziusDocumentTypeEnum.IPMBB);
    }

    @Test
    void getSourceId_whenLanguageIsGerman_thenReturnDocumentIdDe() {
        final Registration registration = registrationGenerator.generate();
        final var factoryUnderTest = new RegistrationDocumentCreationFactory(
                registration,
                null,
                BusinessPartnerGenerator.generate(),
                new byte[]{1, 2, 3, 4, 4, 5, 6},
                Locale.GERMAN,
                DocucomSourceEnvironmentEnum.REFERENCE
        );
        assertThat(factoryUnderTest.getSourceId()).isEqualTo(registration.documentIdDe().toString());
    }

    @Test
    void getSourceEnvironment_whenReferenceIsPassed_thenReturnReference() {
        final var factoryUnderTest = new RegistrationDocumentCreationFactory(
                registrationGenerator.generate(),
                null,
                BusinessPartnerGenerator.generate(),
                new byte[]{1, 2, 3, 4, 4, 5, 6},
                Locale.GERMAN,
                DocucomSourceEnvironmentEnum.REFERENCE
        );
        assertThat(factoryUnderTest.getSourceEnvironment()).isEqualTo(DocucomSourceEnvironmentEnum.REFERENCE.name());
    }

    @Test
    void createDocucomType_whenCalled_thenReturnDocucomTypeWithCorrectDocumentType() {
        final LocalDateTime localDateTime = LocalDateTime.now();
        final var registration = registrationGenerator.generate(r -> r.status(RegistrationStatus.ACTIVE)
                                                                      .registeredOn(LocalDate.of(2024, 3, 8)));
        final byte[] mockedImage = new byte[]{1, 2, 3, 4, 4, 5, 6};
        final var factoryUnderTest = new RegistrationDocumentCreationFactory(
                registration,
                null,
                BusinessPartnerGenerator.generate(),
                mockedImage,
                Locale.GERMAN,
                DocucomSourceEnvironmentEnum.REFERENCE
        );
        try (MockedStatic<LocalDateTime> mockedStatic = mockStatic(LocalDateTime.class)) {
            mockedStatic.when(LocalDateTime::now).thenReturn(localDateTime);

            final DocucomType docucomType = factoryUnderTest.createDocucomType();
            final DocumentType resultedDocumentType = docucomType.getOrder().getDocument();

            assertThat(resultedDocumentType.getDate().toString()).isEqualTo(localDateTime.toString());
            assertThat(resultedDocumentType.getDocType()).isEqualTo(PreziusDocumentTypeEnum.IPMBB.toString());
            assertThat(resultedDocumentType.getLanguage()).isEqualTo(LanguageList.DE);

            assertThat(resultedDocumentType.getCicd().getDepartement()).isEqualTo("TBD-Departement");
            assertThat(resultedDocumentType.getCicd().getOffice()).isEqualTo("TBD-Office");
            assertThat(resultedDocumentType.getCicd().getSection()).isEqualTo("TBD-Section");

            assertThat(resultedDocumentType.getRecipient().getFirstname()).isEqualTo("");
            assertThat(resultedDocumentType.getRecipient().getLastname()).isEqualTo("");
            assertThat(resultedDocumentType.getRecipient().getCountryCode()).isEqualTo("");
            assertThat(resultedDocumentType.getRecipient().getAddressId()).isEqualTo("");

            assertThat(resultedDocumentType.getSender().getFirstname()).isEqualTo("TBD-Firstname");
            assertThat(resultedDocumentType.getSender().getLastname()).isEqualTo("TBD-Lastname");
            assertThat(resultedDocumentType.getSender().getPostalcode()).isEqualTo("TBD-Postalcode");
            assertThat(resultedDocumentType.getSender().getCity()).isEqualTo("TBD-City");
            assertThat(resultedDocumentType.getSender().getMainDepartement()).isEqualTo("TBD-MainDepartement");
            assertThat(resultedDocumentType.getSender().getDepartement()).isEqualTo("TBD-Departement");

            assertThat(resultedDocumentType.getLocation()).isEqualTo("Bern");
        }
    }
}
