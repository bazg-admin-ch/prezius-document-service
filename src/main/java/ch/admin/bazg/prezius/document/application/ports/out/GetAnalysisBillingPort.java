package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBilling;

import java.util.UUID;

public interface GetAnalysisBillingPort {
    AnalysisBilling getAnalysisBilling(UUID orderId);
}
