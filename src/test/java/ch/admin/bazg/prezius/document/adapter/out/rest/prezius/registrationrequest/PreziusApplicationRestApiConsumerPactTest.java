package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.registrationrequest;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.testenvironment.PactConsumerBaseTest;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import java.util.UUID;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings({"ConstantConditions", "SpringJavaInjectionPointsAutowiringInspection"})
@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-application-scs")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class PreziusApplicationRestApiConsumerPactTest extends PactConsumerBaseTest {

    private static final String CONSUMER = "bazg-prezius-document-service";
    private static final String PROVIDER = "bazg-prezius-application-scs";
    private static final String API_PATH = "/prezius-application";
    private static final UUID APPLICATION_ID = UUID.fromString("719df86e-eb0f-4d9a-933d-68460e71e9ab");

    private final PreziusApplicationRestApiAdapter preziusApplicationRestApiAdapter;
    private final MockJeapOAuth2RestClientBuilderFactory mockRestClientBuilderFactory;

    private String applicationReadToken;

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final var semanticApplicationRole = SemanticApplicationRole.builder()
                                                                   .system("prezius")
                                                                   .resource("application")
                                                                   .operation("read")
                                                                   .build();

        applicationReadToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-document-service", JeapAuthenticationContext.SYS)
                                                .withUserRoles(semanticApplicationRole)
                                                .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    V4Pact getApplication(final PactBuilder builder) {
        final String path = API_PATH + "/public-api/applications/" + APPLICATION_ID;

        return builder
                .given("An approved responsibility mark application exists with id 719df86e-eb0f-4d9a-933d-68460e71e9ab")
                .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                                                         .withRequest(httpRequestBuilder -> httpRequestBuilder
                                                                 .header(HttpHeaders.AUTHORIZATION, "Bearer " + applicationReadToken)
                                                                 .method(HttpMethod.GET.name())
                                                                 .path(path))
                                                         .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                                                                  .status(200)
                                                                                  .header("content-type", "application/json")
                                                                                  .body(newJsonBody(body -> body
                                                                                                            .stringValue("applicationType", "NEW_REGISTRATION")
                                                                                                   ).build())
                                                                         )
                                                )
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getApplication")
    void getApplicationType_whenApplicationExists_thenReturnApplicationType() {
        mockRestClientBuilderFactory.getAuthTokenProvider().setAuthToken(applicationReadToken);

        assertThat(preziusApplicationRestApiAdapter.getApplicationType(APPLICATION_ID)).isEqualTo(ApplicationType.NEW_REGISTRATION);
    }
}
