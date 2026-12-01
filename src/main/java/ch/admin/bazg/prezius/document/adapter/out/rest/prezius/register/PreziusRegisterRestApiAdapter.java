package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.register;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.document.application.ports.out.GetRegistrationPort;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.register.publicapi.client.api.GetRegistrationPublicApiApi;
import ch.admin.bazg.prezius.register.publicapi.client.model.GetRegistrationPublicResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.UUID;

@Component
@Profile("!mock-restclient")
@RequiredArgsConstructor
class PreziusRegisterRestApiAdapter implements GetRegistrationPort {

    @Qualifier("preziusRegisterRestClient")
    final RestClient restClient;

    private final GetRegistrationPublicApiApi getRegistrationPublicApiApi;
    private final PreziusRegisterRegistrationMapper mapper;

    @Override
    @Retryable
    public Registration getById(final String registrationId) {
        try {
            final GetRegistrationPublicResponseDto dto = getRegistrationPublicApiApi.getRegistrationById(UUID.fromString(registrationId));
            return mapper.toRegistration(dto);
        } catch (final RestClientResponseException e) {
            if (HttpStatus.NOT_FOUND.equals(e.getStatusCode())) {
                throw new PreziusNotFoundException("Registration with id %s could not be found".formatted(registrationId));
            }
            throw e;
        }
    }

    @Override
    @Retryable
    public byte[] downloadImage(final String url) {
        return restClient.get()
                         .uri(url)
                         .retrieve()
                         .body(byte[].class);
    }
}
