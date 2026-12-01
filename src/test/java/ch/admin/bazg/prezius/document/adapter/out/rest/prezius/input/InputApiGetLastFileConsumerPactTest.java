package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.input;

import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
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

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings({"ConstantConditions", "SpringJavaInjectionPointsAutowiringInspection"})
class InputApiGetLastFileConsumerPactTest extends PactConsumerBaseTest {

    private static final String CONSUMER = "bazg-prezius-document-service";
    private static final String PROVIDER = "bazg-prezius-input-scs";
    private static final String API_PATH = "/prezius-input/public-api/documents/%s/%s/files/last";

    private static final UUID FILE_ID = UUID.fromString("824e14a1-5e80-467e-801f-c6220419378e");
    private static final String DOCUMENT_CORRELATION_ID = "DOC_FOR_LAST_FILE_TEST";
    private static final DocumentType DOCUMENT_TYPE = DocumentType.TEST_REPORT;

    @Autowired
    private PreziusInputRestApiAdapter preziusInputRestApiAdapter;
    @Autowired
    private MockJeapOAuth2RestClientBuilderFactory mockRestClientBuilderFactory;

    private String inputReadToken;

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        // We prepare access tokens with different authorizations to be used in the consumer tests
        final SemanticApplicationRole roleReportRead = SemanticApplicationRole.builder()
                                                                                                .system("prezius")
                                                                                                .resource("report")
                                                                                                .operation("read")
                                                                                                .build();

        this.inputReadToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-client", JeapAuthenticationContext.SYS)
                                               .withUserRoles(roleReportRead)
                                               .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    private RequestResponsePact getLastFileContent(final PactDslWithProvider builder) {
        final String path = API_PATH.formatted(DOCUMENT_CORRELATION_ID, DOCUMENT_TYPE.name());

        return builder
                .given("A PDF content for file ${fileId} and document ${documentCorrelationId} is present", "fileId", FILE_ID.toString(), "documentCorrelationId", DOCUMENT_CORRELATION_ID)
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
    @PactTestFor(pactMethod = "getLastFileContent")
    void testGetLastFileContent() {
        mockRestClientBuilderFactory.getAuthTokenProvider().setAuthToken(inputReadToken);

        final Resource fileContent = preziusInputRestApiAdapter.getLastByDocumentTypeAndId(DOCUMENT_TYPE, DOCUMENT_CORRELATION_ID);

        assertThat(fileContent).isNotNull();
    }
}
