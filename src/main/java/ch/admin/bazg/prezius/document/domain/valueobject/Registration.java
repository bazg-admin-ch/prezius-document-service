package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import lombok.Builder;

import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

@Builder(toBuilder = true)
public record Registration(
        UUID id,
        String businessId,
        UUID documentIdEn,
        UUID documentIdDe,
        UUID documentIdFr,
        UUID documentIdIt,
        String businessPartnerId,
        RegistrationDetailType detailType,
        String businessPartnerName,
        String businessPartnerStreet,
        String businessPartnerZipCode,
        String businessPartnerCity,
        LocalDate registeredOn,
        LocalDate expiresOn,
        LocalDate lastRenewalOn,
        LocalDate deletedOn,
        LocalDate modifiedAt,
        RegistrationStatus status,
        String registrationImageUrl,
        String registrationUrl
) {

    public String getDocumentId(final Locale locale) {
        if (locale.equals(Locale.ENGLISH)) {
            return documentIdEn().toString();
        }
        if (locale.equals(Locale.GERMAN)) {
            return documentIdDe().toString();
        }
        if (locale.equals(Locale.FRENCH)) {
            return documentIdFr().toString();
        }
        if (locale.equals(Locale.ITALIAN)) {
            return documentIdIt().toString();
        }
        throw new IllegalArgumentException("Unsupported locale: %s".formatted(locale));
    }
}
