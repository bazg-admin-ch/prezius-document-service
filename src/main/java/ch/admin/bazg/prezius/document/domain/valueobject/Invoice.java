package ch.admin.bazg.prezius.document.domain.valueobject;

public record Invoice(
        String businessId,
        String businessPartnerId,
        String intermediaryBusinessPartnerId
) {}
