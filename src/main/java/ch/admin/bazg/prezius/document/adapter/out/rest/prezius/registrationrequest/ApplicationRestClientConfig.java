package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.registrationrequest;

import ch.admin.bazg.prezius.application.publicapi.client.ApiClient;
import ch.admin.bazg.prezius.application.publicapi.client.api.GetApplicationApi;
import ch.admin.bit.jeap.security.restclient.JeapOAuth2RestClientBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(ApplicationRestProperties.class)
class ApplicationRestClientConfig {

    private final ApplicationRestProperties props;
    private final JeapOAuth2RestClientBuilderFactory factory;

    @Bean
    @Qualifier
    @Profile("!mock-restclient")
    public RestClient preziusApplicationRestClient() {
        final var requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        return factory.createForClientRegistryId(props.clientId())
                      .requestFactory(requestFactory)
                      .baseUrl(props.apiUrl())
                      .build();
    }

    @Bean
    @Profile("!mock-restclient")
    public GetApplicationApi getApplicationApi(@Qualifier("preziusApplicationRestClient") final RestClient restClient) {
        return new GetApplicationApi(new ApiClient(restClient).setBasePath(props.apiUrl()));
    }
}
