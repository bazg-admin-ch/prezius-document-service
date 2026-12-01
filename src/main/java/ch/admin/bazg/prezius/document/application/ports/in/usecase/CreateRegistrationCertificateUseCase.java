package ch.admin.bazg.prezius.document.application.ports.in.usecase;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public interface CreateRegistrationCertificateUseCase {
    void process(@NotBlank String registrationId, @Nullable String applicationId);
}
