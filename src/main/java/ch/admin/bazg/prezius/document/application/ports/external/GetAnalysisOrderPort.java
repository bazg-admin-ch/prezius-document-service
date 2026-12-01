package ch.admin.bazg.prezius.document.application.ports.external;

import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;

import java.util.UUID;

public interface GetAnalysisOrderPort {
    AnalysisOrder getById(UUID orderId);
}