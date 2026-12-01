package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.common.domain.register.LicenceType;
import ch.admin.bazg.prezius.common.domain.register.MarkType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.common.domain.register.RegistrationType;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.external.docucom.DocumentType;
import ch.admin.bazg.prezius.document.external.docucom.LanguageList;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;

class CertificateDocumentCreationFactoryTest {

    private static final String SOURCE_ID = "250904-PMRM-DG-021194-123";

    private final RegistrationGenerator registrationGenerator = new RegistrationGenerator();
    private ResourceBundleMessageSource messageSource;

    @BeforeEach
    void setUp() {
        messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("lang/messages");
        messageSource.setDefaultEncoding("UTF-8");
    }

    @ParameterizedTest
    @MethodSource("provideLanguageApplicationTypeAndRegistrationType")
    void buildTopicsType_whenOptionalFieldsSet_thenReturnTopicTypeWithCorrectTranslations(
            final Locale locale,
            final ApplicationType applicationType,
            final RegistrationDetailType registrationType,
            final String languageCode
    ) {
        final Registration registration = registrationGenerator.generate(r -> r
                .registeredOn(LocalDate.of(2024, 3, 8))
                .expiresOn(LocalDate.of(2030, 3, 8))
                .lastRenewalOn(LocalDate.of(2024, 4, 8))
                .modifiedAt(LocalDate.of(2024, 5, 8))
                .detailType(registrationType));

        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY).toBuilder()
                .correspondenceLanguage(languageCode)
                .build();
        final byte[] mockedImage = new byte[]{1, 2, 3, 4};
        final var factoryUnderTest = new CertificateDocumentCreationFactory(
                registration,
                businessPartner,
                applicationType,
                mockedImage,
                locale,
                SOURCE_ID,
                DocucomSourceEnvironmentEnum.REFERENCE
        );

        final var registrationType1 = factoryUnderTest.buildTopicsType().getPrezius().getRegistration();

        // Assert basic fields
        assertThat(registrationType1.getBusinessId()).isEqualTo(registration.businessId());
        assertThat(registrationType1.getBusinessPartnerName()).isEqualTo("CompanyName");
        assertThat(registrationType1.getBusinessPartnerAddressStreet()).isEqualTo("Street");
        assertThat(registrationType1.getBusinessPartnerAddressNumber()).isEqualTo("Number");
        assertThat(registrationType1.getBusinessPartnerAddressZipCode()).isEqualTo("ZipCode");
        assertThat(registrationType1.getBusinessPartnerAddressCity()).isEqualTo("City");
        assertThat(registrationType1.getRegisteredOn()).isEqualTo("2024-03-08");
        assertThat(registrationType1.getExpiryOn()).isEqualTo("2030-03-08");
        assertThat(registrationType1.getRenewalOn()).isEqualTo("2024-04-08");
        assertThat(registrationType1.getChangeOn()).isEqualTo("2024-05-08");
        assertThat(registrationType1.getRegistrationImageBase64()).isEqualTo(mockedImage);
        assertThat(registrationType1.getLinkRegistration()).isEqualTo(registration.registrationUrl());

        // Assert translations
        final String certificationKey = "registration.certification." + applicationType.name();
        final String expectedCertification = messageSource.getMessage(certificationKey, null, locale);
        assertThat(registrationType1.getCertification()).isEqualTo(expectedCertification);

        final String registrationTypeKey = "registration.registrationType." + registrationType.getName();
        final String expectedRegistrationType = messageSource.getMessage(registrationTypeKey, null, locale);
        assertThat(registrationType1.getApproval()).isEqualTo(expectedRegistrationType);

        final String statusKey = "registration.status-label." + registration.status();
        final String expectedStatus = messageSource.getMessage(statusKey, null, locale);
        assertThat(registrationType1.getStatus()).isEqualTo(expectedStatus);

        // Check additional info for NEW_REGISTRATION and DELETION (RENEWAL has no additional info)
        if (applicationType == ApplicationType.NEW_REGISTRATION || applicationType == ApplicationType.DELETION) {
            final String additionalInfoKey = "registration.additionalinfo." + applicationType.name() + "." + registrationType.getName();
            final String expectedAdditionalInfo = messageSource.getMessage(additionalInfoKey, null, "", locale);
            assertThat(registrationType1.getAdditionalinfo()).isEqualTo(expectedAdditionalInfo);
        }
    }

    private static Stream<Arguments> provideLanguageApplicationTypeAndRegistrationType() {
        final Locale[] locales = {Locale.GERMAN, Locale.ENGLISH, Locale.FRENCH, Locale.ITALIAN};
        final String[] languageCodes = {"DE", "EN", "FR", "IT" };
        final ApplicationType[] applicationTypes = ApplicationType.values();

        // Based on the properties files, these are the registration types that have translations
        final RegistrationDetailType[] registrationTypes = {
                RegistrationDetailType.fromName("RESPONSIBILITY_MARK"),
                RegistrationDetailType.fromName("COLLECTIVE_RESPONSIBILITY_MARK"),
                RegistrationDetailType.fromName("ASSAYER_LICENCE"),
                RegistrationDetailType.fromName("ASSAYERS_MARK"),
                RegistrationDetailType.fromName("MELTERS_LICENCE"),
                RegistrationDetailType.fromName("MELTERS_MARK"),
                RegistrationDetailType.fromName("INDIVIDUAL_MELTERS_LICENCE"),
                RegistrationDetailType.fromName("INDIVIDUAL_MELTERS_MARK"),
                RegistrationDetailType.fromName("PURCHASE_REGISTRATION"),
                RegistrationDetailType.fromName("PURCHASE_LICENCE"),
                RegistrationDetailType.fromName("ADDITIONAL_LICENCE_FOR_TRADING_IN_BANKING")
        };

        return Stream.of(locales)
                .flatMap(locale -> {
                    int localeIndex = java.util.Arrays.asList(locales).indexOf(locale);
                    return Stream.of(applicationTypes)
                            .flatMap(applicationType ->
                                    Stream.of(registrationTypes)
                                            .map(registrationType ->
                                                    Arguments.of(locale, applicationType, registrationType, languageCodes[localeIndex])
                                            )
                            );
                });
    }

    @Test
    void buildTopicsType_whenOptionalFieldsAreNotSet_thenKeepThemEmptyOrNull() {
        final Registration registration = registrationGenerator.generate(r -> r.detailType(null)
                .registeredOn(null)
                .expiresOn(null)
                .lastRenewalOn(null)
                .deletedOn(null)
                .modifiedAt(null));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(
                BusinessPartner.BusinessPartnerType.COMPANY,
                new BusinessPartner.Address(null, null, null, null, null, "CH", null, "addressType", null)
        ).toBuilder().phoneNumber(null).email(null).build();
        final var factoryUnderTest = new CertificateDocumentCreationFactory(
                registration,
                businessPartner,
                null,
                null,
                Locale.GERMAN,
                SOURCE_ID,
                DocucomSourceEnvironmentEnum.REFERENCE
        );

        final var informationTmarkType = factoryUnderTest.buildTopicsType().getPrezius().getRegistration();

        assertThat(informationTmarkType.getBusinessPartnerAddressStreet()).isEmpty();
        assertThat(informationTmarkType.getBusinessPartnerAddressZipCode()).isEmpty();
        assertThat(informationTmarkType.getBusinessPartnerAddressCity()).isEmpty();
        assertThat(informationTmarkType.getRegisteredOn()).isEmpty();
        assertThat(informationTmarkType.getRegistrationImageBase64()).isNull();
    }

    @Test
    void buildTopicsType_whenAddressNumberIsBlankButStreetIsSet_thenStreetOnlyReturned() {
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(
                BusinessPartner.BusinessPartnerType.COMPANY,
                new BusinessPartner.Address("Street", "   ", "ZipCode", "City", "Region", "Country", null, "addressType", null)
        );
        final var factoryUnderTest = new CertificateDocumentCreationFactory(
                registrationGenerator.generate(),
                businessPartner,
                ApplicationType.NEW_REGISTRATION,
                new byte[]{1, 2, 3},
                Locale.GERMAN,
                SOURCE_ID,
                DocucomSourceEnvironmentEnum.REFERENCE
        );

        final var informationTmarkType = factoryUnderTest.buildTopicsType().getPrezius().getRegistration();

        assertThat(informationTmarkType.getBusinessPartnerAddressStreet()).isEqualTo("Street");
    }

    @Test
    void constructor_whenCalledWithUnsupportedLanguage_thenThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new CertificateDocumentCreationFactory(
                registrationGenerator.generate(),
                BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY),
                ApplicationType.NEW_REGISTRATION,
                new byte[]{1, 2, 3},
                Locale.CHINESE,
                SOURCE_ID,
                DocucomSourceEnvironmentEnum.REFERENCE
        ));
    }

    @Test
    void getDocTypeId_whenCalled_thenReturnTypeMBBLB() {
        final var factoryUnderTest = new CertificateDocumentCreationFactory(
                registrationGenerator.generate(),
                BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY),
                ApplicationType.NEW_REGISTRATION,
                new byte[]{1, 2, 3},
                Locale.GERMAN,
                SOURCE_ID,
                DocucomSourceEnvironmentEnum.REFERENCE
        );

        assertThat(factoryUnderTest.getDocTypeId()).isEqualTo(PreziusDocumentTypeEnum.MBBLB);
        assertThat(factoryUnderTest.getSourceId()).isEqualTo(SOURCE_ID);
        assertThat(factoryUnderTest.getSourceEnvironment()).isEqualTo(DocucomSourceEnvironmentEnum.REFERENCE.name());
    }

    @Test
    void createDocucomType_whenCalled_thenReturnDocucomTypeWithCorrectDocumentType() {
        final LocalDateTime localDateTime = LocalDateTime.now();
        final Registration registration = registrationGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY);
        final var factoryUnderTest = new CertificateDocumentCreationFactory(
                registration,
                businessPartner,
                ApplicationType.NEW_REGISTRATION,
                new byte[]{1, 2, 3},
                Locale.GERMAN,
                SOURCE_ID,
                DocucomSourceEnvironmentEnum.REFERENCE
        );

        try (MockedStatic<LocalDateTime> mockedStatic = mockStatic(LocalDateTime.class, org.mockito.Mockito.CALLS_REAL_METHODS)) {
            mockedStatic.when(LocalDateTime::now).thenReturn(localDateTime);

            final DocucomType docucomType = factoryUnderTest.createDocucomType();
            final DocumentType resultedDocumentType = docucomType.getOrder().getDocument();

            assertThat(resultedDocumentType.getDate().toString()).isEqualTo(localDateTime.toString());
            assertThat(resultedDocumentType.getDocType()).isEqualTo(PreziusDocumentTypeEnum.MBBLB.toString());
            assertThat(resultedDocumentType.getLanguage()).isEqualTo(LanguageList.DE);
            assertThat(resultedDocumentType.getRecipient().getName()).isEqualTo("CompanyName");
            assertThat(resultedDocumentType.getRecipient().getStreet()).isEqualTo("Street");
            assertThat(resultedDocumentType.getRecipient().getStreetNr()).isEqualTo("Number");
            assertThat(resultedDocumentType.getRecipient().getPostalcode()).isEqualTo("ZipCode");
            assertThat(resultedDocumentType.getRecipient().getCity()).isEqualTo("City");
            assertThat(resultedDocumentType.getRecipient().getCountry()).isEqualTo("Country");
            assertThat(resultedDocumentType.getSender().getFirstname()).isEqualTo("TBD-Firstname");
            assertThat(resultedDocumentType.getLocation()).isEqualTo("Bern");
        }
    }

    @Test
    void buildTopicsType_whenAddressNumberIsNullAndStreetIsSet_thenStreetOnlyReturned() {
        final Registration registration = registrationGenerator.generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(
                BusinessPartner.BusinessPartnerType.COMPANY,
                new BusinessPartner.Address("MainStreet", null, "3000", "Bern", null, "CH", null, "addressType", null)
        );
        final var factoryUnderTest = new CertificateDocumentCreationFactory(
                registration,
                businessPartner,
                ApplicationType.NEW_REGISTRATION,
                null,
                Locale.GERMAN,
                SOURCE_ID,
                DocucomSourceEnvironmentEnum.REFERENCE
        );

        final var informationTmarkType = factoryUnderTest.buildTopicsType().getPrezius().getRegistration();

        assertThat(informationTmarkType.getBusinessPartnerAddressStreet()).isEqualTo("MainStreet");
    }
}
