package ch.admin.bazg.prezius.document.testenvironment.mocks;

import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.application.ports.out.GetApplicationPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Profile("mock-restclient")
class MockGetApplicationAdapter implements GetApplicationPort {
    @Override
    public ApplicationType getApplicationType(final UUID applicationId) {
        return ApplicationType.NEW_REGISTRATION;
    }
}
