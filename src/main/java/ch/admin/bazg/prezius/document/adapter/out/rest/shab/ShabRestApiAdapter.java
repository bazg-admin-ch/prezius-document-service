package ch.admin.bazg.prezius.document.adapter.out.rest.shab;

import ch.admin.bazg.prezius.document.application.ports.out.GetImageFromShabPort;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
@Profile("!mock-restclient")
class ShabRestApiAdapter implements GetImageFromShabPort {

    @Qualifier("preziusShabRestClient")
    private final RestClient restClient;

    @Retryable
    public byte[] downloadImageAsBase64Bytes(final String url) {
        return restClient.get()
                        .uri(url)
                        .retrieve()
                        .body(byte[].class);
    }
}
