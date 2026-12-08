package ch.admin.bazg.prezius.document.domain.valueobject;

import java.time.LocalDate;

public record RegistrationCertificateRequest(
        String registrationId,
        String applicationId,
        RegistrationChangeType changeType,
        LocalDate changeDate,
        String certificateRequestId
) {}
