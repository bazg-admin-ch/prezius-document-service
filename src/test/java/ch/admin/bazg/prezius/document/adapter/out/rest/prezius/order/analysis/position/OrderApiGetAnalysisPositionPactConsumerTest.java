package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order.analysis.position;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPosition;
import ch.admin.bazg.prezius.document.testenvironment.PactConsumerBaseTest;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.annotation.Testable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-order-scs")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class OrderApiGetAnalysisPositionPactConsumerTest extends PactConsumerBaseTest {

    private final AnalysisPositionRestApiAdapter analysisPositionRestApiAdapter;
    private final MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    private static final String PROVIDER = "bazg-prezius-order-scs";
    private static final String API_PATH = "/prezius-order/api/public/analysis-positions/%s";
    private static final String ORDER_BUSINESS_ID = "240802-PMHM-08-327834";
    private static final UUID ORDER_ID = UUID.fromString("c24b0d48-b159-4c8a-8b18-ede81cee3752");
    private static final UUID POSITION_ID = UUID.fromString("b2301129-8651-4a82-b3d1-41991e24b0ad");

    private String orderReadToken;


    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final var semanticApplicationRole = SemanticApplicationRole.builder()
                                                                   .system("prezius")
                                                                   .resource("order")
                                                                   .operation("read")
                                                                   .build();

        orderReadToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-document-service", JeapAuthenticationContext.SYS)
                                          .withUserRoles(semanticApplicationRole)
                                          .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    @Testable
    V4Pact getPositionById(final PactBuilder builder) {
        final String path = API_PATH.formatted(POSITION_ID);
        return builder
                .given("An analysisPosition with positionId %s present".formatted(POSITION_ID))
                .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                                                         .withRequest(httpRequestBuilder -> httpRequestBuilder
                                                                 .header(HttpHeaders.AUTHORIZATION, "Bearer " + orderReadToken)
                                                                 .method(HttpMethod.GET.name())
                                                                 .path(path))
                                                         .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                                                                  .status(200)
                                                                                  .header("content-type", "application/json")
                                                                                  .body(
                                                                                          new PactDslJsonBody()
                                                                                                  .uuid("id", POSITION_ID)
                                                                                                  .stringValue("orderBusinessId", ORDER_BUSINESS_ID)
                                                                                                  .uuid("orderId", ORDER_ID)
                                                                                                  .integerType("number")
                                                                                                  .booleanType("analysisDone")
                                                                                       )
                                                                         )
                                                )
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getPositionById")
    void getPositionById_whenCallWithPositionId_thenReceivePositionDto() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(orderReadToken);

        final AnalysisPosition resultPosition = analysisPositionRestApiAdapter.getById(POSITION_ID);

        assertThat(resultPosition.id()).isEqualTo(POSITION_ID);
        assertThat(resultPosition.orderBusinessId()).isEqualTo(ORDER_BUSINESS_ID);
        assertThat(resultPosition.orderId()).isEqualTo(ORDER_ID);
    }
}
