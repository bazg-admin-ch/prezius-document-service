package ch.admin.bazg.prezius.document.domain.valueobject;

import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegistrationTest {

    @Test
    void getDocumentId_whenCallWithSupportedLocale_thenReturnDocumentIdForProvidedLanguage() {
        final UUID documentIdDe = UUID.randomUUID();
        final UUID documentIdFr = UUID.randomUUID();
        final UUID documentIdIt = UUID.randomUUID();
        final UUID documentIdEn = UUID.randomUUID();

        final Registration registration = Registration.builder()
                                                      .documentIdDe(documentIdDe)
                                                      .documentIdFr(documentIdFr)
                                                      .documentIdIt(documentIdIt)
                                                      .documentIdEn(documentIdEn)
                                                      .build();

        assertThat(registration.getDocumentId(Locale.ENGLISH)).isEqualTo(documentIdEn.toString());
        assertThat(registration.getDocumentId(Locale.GERMAN)).isEqualTo(documentIdDe.toString());
        assertThat(registration.getDocumentId(Locale.FRENCH)).isEqualTo(documentIdFr.toString());
        assertThat(registration.getDocumentId(Locale.ITALIAN)).isEqualTo(documentIdIt.toString());
    }

    @Test
    void getDocumentId_whenCallWithUnsupportedLocale_thenThrowIllegalArgumentException() {
        final Registration registration = Registration.builder()
                                                      .documentIdDe(UUID.randomUUID())
                                                      .documentIdFr(UUID.randomUUID())
                                                      .documentIdIt(UUID.randomUUID())
                                                      .documentIdEn(UUID.randomUUID())
                                                      .build();

        assertThrows(IllegalArgumentException.class, () -> registration.getDocumentId(Locale.CHINESE));
    }
}
