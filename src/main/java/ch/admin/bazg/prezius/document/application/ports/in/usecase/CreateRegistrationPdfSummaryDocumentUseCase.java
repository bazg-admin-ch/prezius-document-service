package ch.admin.bazg.prezius.document.application.ports.in.usecase;

import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;

@Validated
public interface CreateRegistrationPdfSummaryDocumentUseCase {
    void process(@NotBlank String registrationId);
}
