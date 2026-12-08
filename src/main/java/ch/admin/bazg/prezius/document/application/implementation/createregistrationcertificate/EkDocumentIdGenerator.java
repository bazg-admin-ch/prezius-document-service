package ch.admin.bazg.prezius.document.application.implementation.createregistrationcertificate;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

final class EkDocumentIdGenerator {

    private static final DateTimeFormatter EK_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyMMdd");

    private EkDocumentIdGenerator() {
    }

    static String generate(final Registration registration, final Locale locale, final UUID applicationId) {
        final int deterministicSuffix = Math.abs(Objects.hash(registration.id(), applicationId, locale.getLanguage())) % 900 + 100;
        return format(registration, locale, LocalDate.now(), deterministicSuffix);
    }

    static String generateForChange(final Registration registration, final Locale locale, final String certificateRequestId, final LocalDate changeDate) {
        Objects.requireNonNull(certificateRequestId, "certificateRequestId must not be null for a change certificate");
        final int deterministicSuffix = (int) (Math.abs((long) Objects.hash(registration.id(), certificateRequestId, locale.getLanguage())) % 900) + 100;
        return format(registration, locale, changeDate, deterministicSuffix);
    }

    private static String format(final Registration registration, final Locale locale, final LocalDate date, final int deterministicSuffix) {
        final String dateStr = date.format(EK_DATE_FORMATTER);
        final String detailTypeCode = Optional.ofNullable(registration.detailType())
                                              .map(RegistrationDetailType::getCode)
                                              .orElseThrow(() -> new IllegalStateException(
                                                      "detailType must not be null for EMK document ID generation"
                                              ));
        final String languageCode = switch (locale.getLanguage()) {
            case "de" -> "DG";
            case "en" -> "DE";
            case "fr" -> "DF";
            case "it" -> "DI";
            default -> "DG";
        };
        final String registrationNumber = registration.businessId().contains("-")
                ? registration.businessId().substring(registration.businessId().lastIndexOf('-') + 1)
                : registration.businessId();
        return "%s-PM%s-%s-%s-%d".formatted(dateStr, detailTypeCode, languageCode, registrationNumber, deterministicSuffix);
    }
}
