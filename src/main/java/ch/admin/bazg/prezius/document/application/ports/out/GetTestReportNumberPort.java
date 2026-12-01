package ch.admin.bazg.prezius.document.application.ports.out;

import java.util.UUID;

public interface GetTestReportNumberPort {

    String getTestReportNumber(UUID positionId);
}
