package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order.analysis;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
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

import static ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisOption.FUSED_LEAD_PATH;
import static ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType.CONFORMITY_EVALUATION;
import static org.assertj.core.api.Assertions.assertThat;

@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-order-scs")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class OrderApiGetAnalysisOrderPactConsumerTest extends PactConsumerBaseTest {

    private final AnalysisOrderRestApiAdapter ordersServicePublicRestApiAdapter;
    private final MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    private static final String PROVIDER = "bazg-prezius-order-scs";
    private static final String API_PATH = "/prezius-order/api/public/analysis-orders/%s";

    private String orderReadToken;
    //Values
    private static final String ORDER_BUSINESS_ID = "240802-PMHM-08-327834";
    private static final UUID ORDER_ID = UUID.fromString("22acc407-67a1-4717-8551-4b9b7ba43400");
    private static final UUID POSITION_ID = UUID.fromString("b2301129-8651-4a82-b3d1-41991e24b0ad");
    private static final String BUSINESS_PARTNER_ID = "1000131412";
    private static final String INTERMEDIARY_PARTNER_ID = "1000131412";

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
    V4Pact getOrderById(final PactBuilder builder) {
        final String path = API_PATH.formatted(ORDER_ID);
        return builder
                .given("An analysis order with id %s is present".formatted(ORDER_ID))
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
                                                                                                  .uuid("id", ORDER_ID)
                                                                                                  .stringValue("orderBusinessId", ORDER_BUSINESS_ID)
                                                                                                  .stringValue("businessPartnerId", BUSINESS_PARTNER_ID)
                                                                                                  .stringValue("intermediaryBusinessPartnerId", INTERMEDIARY_PARTNER_ID)
                                                                                                  .stringValue("analysisType", "CONFORMITY_EVALUATION")
                                                                                                  .stringValue("analysisOption", "FUSED_LEAD_PATH")
                                                                                                  .booleanType("arbitraryAnalysisNeeded")
                                                                                                  .booleanType("ag")
                                                                                                  .booleanType("au")
                                                                                                  .booleanType("pd")
                                                                                                  .booleanType("pt")
                                                                                                  .minArrayLike("positions", 1)
                                                                                                  .uuid("id", POSITION_ID)
                                                                                                  .integerType("number")
                                                                                                  .booleanType("analysisDone")
                                                                                                  .closeObject()
                                                                                                  .closeArray()
                                                                                       )
                                                                         )
                                                )
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getOrderById")
    void getOrderById_whenCallWithOrderBusinessId_thenReceiveOrderDto() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(orderReadToken);

        final AnalysisOrder resultOrder = ordersServicePublicRestApiAdapter.getById(ORDER_ID);

        assertThat(resultOrder.id()).isEqualTo(ORDER_ID);
        assertThat(resultOrder.orderBusinessId()).isEqualTo(ORDER_BUSINESS_ID);
        assertThat(resultOrder.businessPartnerId()).isEqualTo(BUSINESS_PARTNER_ID);
        assertThat(resultOrder.intermediaryBusinessPartnerId()).isEqualTo(INTERMEDIARY_PARTNER_ID);
        assertThat(resultOrder.analysisType()).isEqualTo(CONFORMITY_EVALUATION);
        assertThat(resultOrder.analysisOption()).isEqualTo(FUSED_LEAD_PATH);
        assertThat(resultOrder.positions()).allSatisfy(position -> assertThat(position.id()).isNotNull());
        assertThat(resultOrder.positions()).hasSizeGreaterThan(0);
    }
}
