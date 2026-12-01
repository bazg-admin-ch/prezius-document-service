package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.registrationrequest;

import ch.admin.bazg.prezius.application.publicapi.client.api.GetApplicationApi;
import ch.admin.bazg.prezius.application.publicapi.client.model.RegistrationApplicationDto;
import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.document.application.ports.out.GetApplicationPort;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientResponseException;

import java.util.UUID;

@Component
@Profile("!mock-restclient")
@RequiredArgsConstructor
class PreziusApplicationRestApiAdapter implements GetApplicationPort {

    private final GetApplicationApi getApplicationApi;

    @Override
    @Retryable
    public ApplicationType getApplicationType(final UUID applicationId) {
        try {
            final RegistrationApplicationDto dto = getApplicationApi.getApplication(applicationId);
            return mapApplicationType(dto.getApplicationType());
        } catch (final RestClientResponseException e) {
            if (HttpStatus.NOT_FOUND.equals(e.getStatusCode())) {
                throw new PreziusNotFoundException("Application %s not found".formatted(applicationId));
            }
            throw e;
        }
    }

    ApplicationType mapApplicationType(final ch.admin.bazg.prezius.application.publicapi.client.model.ApplicationType apiType) {
        if (apiType == null) {
            return null;
        }
        return switch (apiType) {
            case NEW_REGISTRATION -> ApplicationType.NEW_REGISTRATION;
            case RENEWAL -> ApplicationType.RENEWAL;
            case DELETION -> ApplicationType.DELETION;
        };
    }
}
