package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.input;

import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.document.generators.PdfFileSample;
import ch.admin.bazg.prezius.document.testenvironment.PactConsumerBaseTest;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;

import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings({"ConstantConditions", "SpringJavaInjectionPointsAutowiringInspection"})
class InputApiGetFileByIdConsumerPactTest extends PactConsumerBaseTest {

    private static final String CONSUMER = "bazg-prezius-document-service";
    private static final String PROVIDER = "bazg-prezius-input-scs";
    private static final String API_PATH = "/prezius-input/public-api";

    private static final String FILE_ID = "b6a7b9bd-b8f2-4c25-9a68-d8865aa2ff74";

    @Autowired
    private PreziusInputRestApiAdapter preziusInputRestApiAdapter;
    @Autowired
    private MockJeapOAuth2RestClientBuilderFactory mockRestClientBuilderFactory;

    private String inputReadToken;

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        // We prepare access tokens with different authorizations to be used in the consumer tests
        final SemanticApplicationRole roleInvoiceRead = SemanticApplicationRole.builder()
                                                                                                  .system("prezius")
                                                                                                  .resource("invoice")
                                                                                                  .operation("read")
                                                                                                  .build();

        this.inputReadToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-client", JeapAuthenticationContext.SYS)
                                               .withUserRoles(roleInvoiceRead)
                                               .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    private RequestResponsePact getFileContent(final PactDslWithProvider builder) {
        final String path = API_PATH + "/files/" + FILE_ID;

        return builder
                .given("A PDF content for file ${fileId} and document ${documentCorrelationId} is present", "fileId", FILE_ID, "documentCorrelationId", "pactGetFileCorrelationId")
                .uponReceiving("A GET request to " + path)
                .path(path)
                .method("GET")
                .headers(HttpHeaders.AUTHORIZATION, "Bearer " + inputReadToken)
                .willRespondWith()
                .status(200)
                .matchHeader(HttpHeaders.CONTENT_TYPE, "application/pdf", "application/pdf")
                .withBinaryData(PdfFileSample.pdfContent, "application/pdf")
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getFileContent")
    void testGetFileContent() {
        mockRestClientBuilderFactory.getAuthTokenProvider().setAuthToken(inputReadToken);

        final Resource fileContent = preziusInputRestApiAdapter.getById(FILE_ID);

        assertThat(fileContent).isNotNull();
    }
}
