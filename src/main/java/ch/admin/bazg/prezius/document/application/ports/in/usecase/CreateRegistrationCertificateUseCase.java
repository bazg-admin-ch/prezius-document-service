package ch.admin.bazg.prezius.document.application.ports.in.usecase;

import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationCertificateRequest;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public interface CreateRegistrationCertificateUseCase {
    default void process(@NotBlank final String registrationId, @Nullable final String applicationId) {
        process(new RegistrationCertificateRequest(registrationId, applicationId, null, null, null));
    }

    void process(RegistrationCertificateRequest request);
}
