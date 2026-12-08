package ch.admin.bazg.prezius.document.application.implementation.createregistrationcertificate;

import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EkDocumentIdGeneratorTest {

    private static final UUID FIXED_APPLICATION_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final RegistrationGenerator registrationGenerator = new RegistrationGenerator();

    @Test
    void generateForChange_whenTwoExampleRequestsHaveSameChangeDate_thenTheirSuffixesDiffer() {
        final Registration registration = registrationGenerator.generate(r -> r.id(UUID.fromString("00000000-0000-0000-0000-000000000003")));
        final LocalDate date = LocalDate.of(2025, 9, 4);

        final String first = EkDocumentIdGenerator.generateForChange(registration, Locale.FRENCH, "certificate-request-1", date);
        final String second = EkDocumentIdGenerator.generateForChange(registration, Locale.FRENCH, "certificate-request-2", date);

        assertThat(first).matches("250904-PMRM-DF-021194-\\d{3}");
        assertThat(second).matches("250904-PMRM-DF-021194-\\d{3}").isNotEqualTo(first);
    }

    @Test
    void generate_whenLocaleIsGerman_thenUseLanguageCodeDG() {
        final Registration registration = registrationGenerator.generate();

        assertThat(generateWithFixedDate(registration, Locale.GERMAN))
                .matches("250904-PM" + registration.detailType().getCode() + "-DG-021194-\\d{3}");
    }

    @Test
    void generate_whenLocaleIsEnglish_thenUseLanguageCodeDE() {
        final Registration registration = registrationGenerator.generate();

        assertThat(generateWithFixedDate(registration, Locale.ENGLISH))
                .matches("250904-PM" + registration.detailType().getCode() + "-DE-021194-\\d{3}");
    }

    @Test
    void generate_whenLocaleIsFrench_thenUseLanguageCodeDF() {
        final Registration registration = registrationGenerator.generate();

        assertThat(generateWithFixedDate(registration, Locale.FRENCH))
                .matches("250904-PM" + registration.detailType().getCode() + "-DF-021194-\\d{3}");
    }

    @Test
    void generate_whenLocaleIsItalian_thenUseLanguageCodeDI() {
        final Registration registration = registrationGenerator.generate();

        assertThat(generateWithFixedDate(registration, Locale.ITALIAN))
                .matches("250904-PM" + registration.detailType().getCode() + "-DI-021194-\\d{3}");
    }

    @Test
    void generate_whenLocaleIsUnknown_thenUseLanguageCodeDG() {
        final Registration registration = registrationGenerator.generate();

        assertThat(generateWithFixedDate(registration, Locale.CHINESE))
                .matches("250904-PM" + registration.detailType().getCode() + "-DG-021194-\\d{3}");
    }

    @Test
    void generate_whenDetailTypeIsNull_thenThrowIllegalStateException() {
        final Registration registration = registrationGenerator.generate(r -> r.detailType(null));

        assertThatThrownBy(() -> generateWithFixedDate(registration, Locale.GERMAN))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("detailType must not be null for EMK document ID generation");
    }

    @Test
    void generate_whenBusinessIdHasNoDash_thenUseWholeBusinessId() {
        final Registration registration = registrationGenerator.generate(r -> r.businessId("REGISTRATION123"));

        assertThat(generateWithFixedDate(registration, Locale.GERMAN))
                .matches("250904-PM" + registration.detailType().getCode() + "-DG-REGISTRATION123-\\d{3}");
    }

    @Test
    void generate_whenBusinessIdHasDash_thenUsePartAfterLastDash() {
        final Registration registration = registrationGenerator.generate(r -> r.businessId("PM-RM-021194"));

        assertThat(generateWithFixedDate(registration, Locale.GERMAN))
                .matches("250904-PM" + registration.detailType().getCode() + "-DG-021194-\\d{3}");
    }

    @Test
    void generate_whenCalledTwiceWithSameInputs_thenReturnSameSourceId() {
        final Registration registration = registrationGenerator.generate();

        final String first = generateWithFixedDate(registration, Locale.GERMAN);
        final String second = generateWithFixedDate(registration, Locale.GERMAN);

        assertThat(first).isEqualTo(second);
    }

    @Test
    void generate_whenCalledWithDifferentApplicationIds_thenReturnDifferentSourceIds() {
        final Registration registration = registrationGenerator.generate();
        final UUID otherId = UUID.fromString("00000000-0000-0000-0000-000000000002");

        final String first = generateWithFixedDate(registration, Locale.GERMAN, FIXED_APPLICATION_ID);
        final String second = generateWithFixedDate(registration, Locale.GERMAN, otherId);

        assertThat(first).isNotEqualTo(second);
    }

    private String generateWithFixedDate(final Registration registration, final Locale locale) {
        return generateWithFixedDate(registration, locale, FIXED_APPLICATION_ID);
    }

    private String generateWithFixedDate(final Registration registration, final Locale locale, final UUID applicationId) {
        final LocalDate fixedDate = LocalDate.of(2025, 9, 4);
        try (MockedStatic<LocalDate> mockedLocalDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS)) {
            mockedLocalDate.when(LocalDate::now).thenReturn(fixedDate);
            return EkDocumentIdGenerator.generate(registration, locale, applicationId);
        }
    }
}
