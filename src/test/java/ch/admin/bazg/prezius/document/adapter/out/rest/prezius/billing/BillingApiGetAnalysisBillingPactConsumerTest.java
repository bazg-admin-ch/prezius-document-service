package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Metal;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisOption;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType;
import ch.admin.bazg.prezius.document.application.ports.out.GetAnalysisBillingPort;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBilling;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static org.assertj.core.api.Assertions.assertThat;

@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-billing-scs")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class BillingApiGetAnalysisBillingPactConsumerTest extends PactConsumerBaseTest {

    private final GetAnalysisBillingPort getAnalysisBillingPort;
    private final MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    private static final String PROVIDER = "bazg-prezius-billing-scs";
    private static final String API_PATH = "/prezius-billing/api/public/analysis-orders/%s/billings";

    private String billingToken;
    //Values
    private final String ORDER_BUSINESS_ID = "250129-PMAN-09-828992";
    private final UUID ORDER_ID = UUID.fromString("83c9d176-ecf2-497c-8f87-1c557741fe01");

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final var semanticApplicationRole = SemanticApplicationRole.builder()
                .system("prezius")
                .resource("billing")
                .operation("read")
                .build();

        billingToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-client", JeapAuthenticationContext.SYS)
                .withUserRoles(semanticApplicationRole)
                .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    @Testable
    V4Pact getBilling(final PactBuilder builder) {
        final String path = API_PATH.formatted(ORDER_ID);
        return builder
                .given("A finalized billing for analysis order %s is present".formatted(ORDER_ID))
                .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                        .withRequest(httpRequestBuilder -> httpRequestBuilder
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + billingToken)
                                .method(HttpMethod.GET.name())
                                .path(path))
                        .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                .status(200)
                                .header("content-type", "application/json")
                                .body(newJsonBody(body -> body
                                        .stringValue("orderBusinessId", ORDER_BUSINESS_ID)
                                        .stringType("office", "CDFC")
                                        .stringType("businessPartnerId", "12345678")
                                        .stringValue("intermediaryBusinessPartnerId", null)
                                        .array("billingPositions", a -> a
                                                .object(o -> o
                                                        .stringType("id", "9118bf87-af39-461b-b2a7-11b8562dcab7")
                                                        .numberValue("positionNumber", 1)
                                                        .numberValue("price", 980)
                                                        .stringValue("description", "desc"))
                                                .object(o -> o
                                                        .stringType("id", "223d1bcf-0f67-43f9-a0c6-7507c4edfc36")
                                                        .numberValue("positionNumber", 2)
                                                        .numberValue("price", 980)
                                                        .stringValue("description", "desc")))
                                        .numberValue("shippingFee", 17.9)
                                        .object("packingFee", o -> o
                                                .numberValue("totalPrice", 22.5)
                                                .numberValue("hours", 0.25))
                                        .array("metals", a -> a.stringValue("GOLD").stringValue("PLATINUM"))
                                        .numberValue("totalCostNoVat", 2000.4)
                                        .numberValue("totalCostWithVat", 2160.98)
                                        .object("vat", o -> o
                                                .numberValue("vatSubjectAmount", 1982.5)
                                                .numberValue("vatPercent", 8.1)
                                                .numberValue("vatAmount", 160.58))
                                        .stringValue("analysisType", "DETERMINATION_ON_MELTING_POINT")
                                        .stringValue("analysisOption", "FUSED_LEAD_PATH")
                                        .stringType("clientReference", "clientReference")
                                ).build())
                        )
                )
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getBilling")
    void getBilling_whenCallWithOrderId_thenReceiveAnalysisBilling() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(billingToken);

        final AnalysisBilling billing = getAnalysisBillingPort.getAnalysisBilling(ORDER_ID);

        assertThat(billing.orderBusinessId()).isEqualTo(ORDER_BUSINESS_ID);
        assertThat(billing.office()).isEqualTo(ControlOffice.CDFC);
        assertThat(billing.businessPartnerId()).isEqualTo("12345678");
        assertThat(billing.intermediaryBusinessPartnerId()).isNull();
        assertThat(billing.analysisType()).isEqualTo(AnalysisType.DETERMINATION_ON_MELTING_POINT);
        assertThat(billing.analysisOption()).isEqualTo(AnalysisOption.FUSED_LEAD_PATH);
        assertThat(billing.metals()).isEqualTo(List.of(Metal.GOLD, Metal.PLATINUM));
        assertThat(billing.billingPositions()).hasSize(2);
        assertThat(billing.billingPositions().getFirst().positionNumber()).isEqualTo(1);
        assertThat(billing.billingPositions().getFirst().price()).isEqualTo(new BigDecimal("980"));
        assertThat(billing.billingPositions().get(1).positionNumber()).isEqualTo(2);
        assertThat(billing.billingPositions().get(1).price()).isEqualTo(new BigDecimal("980"));
        assertThat(billing.shippingFee()).isEqualTo(new BigDecimal("17.9"));
        assertThat(billing.packingFee().totalPrice()).isEqualTo(new BigDecimal("22.5"));
        assertThat(billing.packingFee().hours()).isEqualTo(new BigDecimal("0.25"));
        assertThat(billing.totalCostNoVat()).isEqualTo(new BigDecimal("2000.4"));
        assertThat(billing.totalCostWithVat()).isEqualTo(new BigDecimal("2160.98"));
        assertThat(billing.vat().vatSubjectAmount()).isEqualTo(new BigDecimal("1982.5"));
        assertThat(billing.vat().vatPercent()).isEqualTo(new BigDecimal("8.1"));
        assertThat(billing.vat().vatAmount()).isEqualTo(new BigDecimal("160.58"));
        assertThat(billing.metals()).hasSize(2);
    }
}
