package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.HallmarkingType;
import ch.admin.bazg.prezius.document.application.ports.out.GetHallmarkingBillingPort;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;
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
import java.util.UUID;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static org.assertj.core.api.Assertions.assertThat;

@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-billing-scs")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class HallmarkingBillingApiPactConsumerTest extends PactConsumerBaseTest {

    private final GetHallmarkingBillingPort getHallmarkingBillingPort;
    private final MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    private static final String PROVIDER = "bazg-prezius-billing-scs";
    private static final String API_PATH = "/prezius-billing/api/public/hallmarking-orders/%s/billings";

    private String billingReadToken;
    private final UUID ORDER_ID = UUID.fromString("d4a3ecb9-695c-4822-8e21-157a620ead0e");
    private final UUID POSTION_ID = UUID.fromString("9118bf87-af39-461b-b2a7-11b8562dcab7");

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final var semanticApplicationRole = SemanticApplicationRole.builder()
                                                                   .system("prezius")
                                                                   .resource("billing")
                                                                   .operation("read")
                                                                   .build();

        billingReadToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-document-service", JeapAuthenticationContext.SYS)
                                            .withUserRoles(semanticApplicationRole)
                                            .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    @Testable
    V4Pact getBillingById(final PactBuilder builder) {
        final String path = API_PATH.formatted(ORDER_ID);
        return builder
                .given("A billing for hallmarking order %s is present".formatted(ORDER_ID))
                .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                                                         .withRequest(httpRequestBuilder -> httpRequestBuilder
                                                                 .header(HttpHeaders.AUTHORIZATION, "Bearer " + billingReadToken)
                                                                 .method(HttpMethod.GET.name())
                                                                 .path(path))
                                                         .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                                                                  .status(200)
                                                                                  .header("content-type", "application/json")
                                                                                  .body(
                                                                                          newJsonBody(body -> body
                                                                                                              .uuid("orderId", ORDER_ID)
                                                                                                              .stringType("orderBusinessId", "240513-PMHM-03-079352")
                                                                                                              .stringType("office", "BIEC")
                                                                                                              .stringType("businessPartnerId", "12345678")
                                                                                                              .stringValue("intermediaryBusinessPartnerId", null)
                                                                                                              .array("billingPositions", a -> a
                                                                                                                      .object(o -> o
                                                                                                                              .uuid("id", POSTION_ID)
                                                                                                                              .numberValue("positionNumber", 1)
                                                                                                                              .stringType("goodsType", "JEWELRY")
                                                                                                                              .booleanValue("silver", true)
                                                                                                                              .booleanValue("gold", true)
                                                                                                                              .booleanValue("platinum", false)
                                                                                                                              .booleanValue("palladium", false)
                                                                                                                              .numberValue("notContestedBatchCount", 2)
                                                                                                                              .numberValue("notContestedPieceCount", 15)
                                                                                                                              .stringValue("clientReference", "clientReference")
                                                                                                                              .stringValue("hallmarkingMethod", "MECHANICAL")
                                                                                                                              .stringValue("hallmarkingType", "DOUBLE")
                                                                                                                              .numberValue("pricePerPiece", 3.00)
                                                                                                                              .numberValue("price", 6.00)
                                                                                                                             )
                                                                                                                    )
                                                                                                              .numberValue("acceptanceFee", 2.00)
                                                                                                              .numberValue("shippingFee", 3.00)
                                                                                                              .object("onSiteControlHallmarkingFee", o -> o
                                                                                                                      .numberValue("totalPrice", 5.70)
                                                                                                                      .numberType("hours"))
                                                                                                              .object("onSiteTransferFee", o -> o
                                                                                                                      .numberValue("totalPrice", 6.40)
                                                                                                                      .numberType("hours"))
                                                                                                              .numberValue("transferFee", 3.40)
                                                                                                              .object("packingFee", o -> o
                                                                                                                      .numberValue("totalPrice", 8.70)
                                                                                                                      .numberType("hours"))
                                                                                                              .object("complaintControlFee", o -> o
                                                                                                                      .numberValue("totalPrice", 9.70)
                                                                                                                      .numberType("hours"))
                                                                                                              .numberType("additionalContractFee", 4.70)
                                                                                                              .numberType("totalCostNoVat", 90.00)
                                                                                                              .numberType("totalCostWithVat", 98.10)
                                                                                                              .object("vat", o -> o
                                                                                                                      .numberValue("vatSubjectAmount", 10.0)
                                                                                                                      .numberValue("vatPercent", 8.10)
                                                                                                                      .numberValue("vatAmount", 8.10))
                                                                                                     ).build()
                                                                                       )
                                                                         )
                                                )
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getBillingById")
    void getBillingById_whenCallWithOrderId_thenReceiveBilling() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(billingReadToken);

        final HallmarkingBilling resultBilling = getHallmarkingBillingPort.getHallmarkingBilling(ORDER_ID);

        assertThat(resultBilling.orderId()).isEqualTo(ORDER_ID);
        assertThat(resultBilling.orderBusinessId()).isEqualTo("240513-PMHM-03-079352");
        assertThat(resultBilling.office()).isEqualTo(ControlOffice.BIEC);
        assertThat(resultBilling.businessPartnerId()).isEqualTo("12345678");
        assertThat(resultBilling.intermediaryBusinessPartnerId()).isNull();
        assertPositions(resultBilling);
        assertThat(resultBilling.shippingFee()).isEqualTo(BigDecimal.valueOf(3.00));
        assertThat(resultBilling.onSiteControlHallmarkingFee().totalPrice()).isEqualTo(BigDecimal.valueOf(5.70));
        assertThat(resultBilling.onSiteTransferFee().totalPrice()).isEqualTo(BigDecimal.valueOf(6.40));
        assertThat(resultBilling.transferFee()).isEqualTo(BigDecimal.valueOf(3.40));
        assertThat(resultBilling.packingFee().totalPrice()).isEqualTo(BigDecimal.valueOf(8.70));
        assertThat(resultBilling.complaintControlFee().totalPrice()).isEqualTo(BigDecimal.valueOf(9.70));
        assertThat(resultBilling.additionalContractFee()).isEqualTo(BigDecimal.valueOf(4.70));
        assertThat(resultBilling.totalCostNoVat()).isEqualTo(BigDecimal.valueOf(90.00));
        assertThat(resultBilling.totalCostWithVat()).isEqualTo(BigDecimal.valueOf(98.10));
        assertVat(resultBilling);
    }

    private void assertPositions(final HallmarkingBilling resultBilling) {
        assertThat(resultBilling.billingPositions()).hasSize(1);
        assertThat(resultBilling.billingPositions().getFirst().id()).isEqualTo(POSTION_ID);
        assertThat(resultBilling.billingPositions().getFirst().positionNumber()).isEqualTo(1);
        assertThat(resultBilling.billingPositions().getFirst().goodsType()).isEqualTo(GoodsType.JEWELRY);
        assertThat(resultBilling.billingPositions().getFirst().silver()).isTrue();
        assertThat(resultBilling.billingPositions().getFirst().gold()).isTrue();
        assertThat(resultBilling.billingPositions().getFirst().palladium()).isFalse();
        assertThat(resultBilling.billingPositions().getFirst().platinum()).isFalse();
        assertThat(resultBilling.billingPositions().getFirst().notContestedBatchCount()).isEqualTo(2);
        assertThat(resultBilling.billingPositions().getFirst().notContestedPieceCount()).isEqualTo(15);
        assertThat(resultBilling.billingPositions().getFirst().clientReference()).isEqualTo("clientReference");
        assertThat(resultBilling.billingPositions().getFirst().hallmarkingMethod()).isEqualTo(HallmarkingBilling.AggregatedHallmarkingMethod.MECHANICAL);
        assertThat(resultBilling.billingPositions().getFirst().hallmarkingType()).isEqualTo(HallmarkingType.DOUBLE);
        assertThat(resultBilling.billingPositions().getFirst().pricePerPiece()).isEqualTo(BigDecimal.valueOf(3.00));
        assertThat(resultBilling.billingPositions().getFirst().price()).isEqualTo(BigDecimal.valueOf(6.00));
    }

    private void assertVat(final HallmarkingBilling resultBilling) {
        assertThat(resultBilling.vat().vatSubjectAmount()).isEqualTo(BigDecimal.valueOf(10.00));
        assertThat(resultBilling.vat().vatPercent()).isEqualTo(BigDecimal.valueOf(8.10));
        assertThat(resultBilling.vat().vatAmount()).isEqualTo(BigDecimal.valueOf(8.10));
    }
}
