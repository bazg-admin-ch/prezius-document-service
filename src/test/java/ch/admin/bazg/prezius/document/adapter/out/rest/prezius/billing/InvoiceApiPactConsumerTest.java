package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.document.application.ports.out.GetInvoicePort;
import ch.admin.bazg.prezius.document.domain.valueobject.Invoice;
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

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static org.assertj.core.api.Assertions.assertThat;

@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-billing-scs")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class InvoiceApiPactConsumerTest extends PactConsumerBaseTest {

    private final GetInvoicePort getInvoicePort;
    private final MockJeapOAuth2RestClientBuilderFactory restClientBuilderFactory;

    private static final String PROVIDER = "bazg-prezius-billing-scs";
    private static final String API_PATH = "/prezius-billing/api/public/invoices/%s";

    private String billingReadToken;
    private final UUID INVOICE_ID = UUID.fromString("02649b66-753d-442b-9ebe-c0a56bb9e1a9");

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
    V4Pact getInvoice(final PactBuilder builder) {
        final String path = API_PATH.formatted(INVOICE_ID);
        return builder
                .given("An invoice with id 02649b66-753d-442b-9ebe-c0a56bb9e1a9 is present")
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
                                                                                                              .uuid("id", INVOICE_ID)
                                                                                                              .stringType("businessId", "240515-PMIG-04-243690")
                                                                                                              .stringType("businessPartnerId", "1000131417")
                                                                                                              .stringType("intermediaryBusinessPartnerId", "1000131412")
                                                                                                              .stringType("office", "BASC")
                                                                                                     ).build()
                                                                                       )
                                                                         )
                                                )
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getInvoice")
    void getInvoice_whenCallWithInvoiceId_thenReceiveInvoice() {
        restClientBuilderFactory.getAuthTokenProvider().setAuthToken(billingReadToken);

        final Invoice invoice = getInvoicePort.getInvoice(INVOICE_ID.toString());
        assertThat(invoice.businessId()).isEqualTo("240515-PMIG-04-243690");
        assertThat(invoice.businessPartnerId()).isEqualTo("1000131417");
        assertThat(invoice.intermediaryBusinessPartnerId()).isEqualTo("1000131412");
    }
}
