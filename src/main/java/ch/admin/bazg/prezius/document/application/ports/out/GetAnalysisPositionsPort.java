package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPosition;

import java.util.UUID;

public interface GetAnalysisPositionsPort {

    AnalysisPosition getById(UUID positionId);
}