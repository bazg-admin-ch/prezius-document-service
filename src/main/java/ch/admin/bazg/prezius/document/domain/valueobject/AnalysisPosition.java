package ch.admin.bazg.prezius.document.domain.valueobject;

import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record AnalysisPosition(
        UUID id,
        UUID orderId,
        String orderBusinessId,
        int number,
        String description
) {}
