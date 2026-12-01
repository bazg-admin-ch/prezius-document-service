package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.register;

import ch.admin.bazg.prezius.register.publicapi.client.ApiClient;
import ch.admin.bazg.prezius.register.publicapi.client.api.GetRegistrationPublicApiApi;
import ch.admin.bit.jeap.security.restclient.JeapOAuth2RestClientBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
@RequiredArgsConstructor
class RegisterRestClientConfig {

    private final RegisterRestProperties registerRestProperties;
    private final JeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    @Bean
    @Qualifier
    @Profile("!mock-restclient")
    public RestClient preziusRegisterRestClient() {
        final String clientId = registerRestProperties.clientId();
        final String baseUrl = this.registerRestProperties.apiUrl();
        final var requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(Duration.ofSeconds(3));

        return restClientBuilderFactory
                .createForClientRegistryId(clientId)
                .requestFactory(requestFactory)
                .baseUrl(baseUrl)
                .build();
    }

    @Bean
    @Profile("!mock-restclient")
    public GetRegistrationPublicApiApi getRegistrationPublicApiApi(@Qualifier("preziusRegisterRestClient") final RestClient restClient) {
        return new GetRegistrationPublicApiApi(new ApiClient(restClient).setBasePath(registerRestProperties.apiUrl()));
    }
}
