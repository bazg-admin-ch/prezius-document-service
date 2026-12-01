package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;

import java.util.UUID;

public interface GetApplicationPort {
    ApplicationType getApplicationType(UUID applicationId);
}
