package ch.admin.bazg.prezius.document.application.ports.in.usecase;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
public interface CreateCostSummaryDocumentUseCase {
    void process(@NotNull UUID billableId, @NotNull BillingType billingType);

    enum BillingType {
        HALLMARKING_ORDER,
        ANALYSIS_ORDER,
        APPLICATION,
        MANUAL,
        REGISTRATION
    }
}
