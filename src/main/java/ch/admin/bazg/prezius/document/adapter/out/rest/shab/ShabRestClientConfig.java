package ch.admin.bazg.prezius.document.adapter.out.rest.shab;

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
class ShabRestClientConfig {

    @Bean
    @Qualifier
    @Profile("!mock-restclient")
    public RestClient preziusShabRestClient() {
        final var requestFactory = new JdkClientHttpRequestFactory();
        requestFactory.setReadTimeout(Duration.ofSeconds(3));

        return RestClient
                .builder()
                .requestFactory(requestFactory)
                .build();
    }
}
