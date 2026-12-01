package ch.admin.bazg.prezius.document.application.ports.in.usecase;

import java.util.UUID;

public interface PublishTestReportDocumentUseCase {

    void process(UUID positionId);
}
