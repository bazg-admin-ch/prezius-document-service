package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration;

import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeDtoFactory;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.DocTypeRegistrationDto;
import ch.admin.bazg.prezius.document.testenvironment.PactConsumerBaseTest;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SuppressWarnings({"ConstantConditions"})
class DocBoxDocumentTypeRegistrationServiceConsumerPactTest extends PactConsumerBaseTest {

    private static final String CONSUMER = "bazg-prezius-document-service";
    private static final String PROVIDER = "bazg-docbox-storage-service";
    private static final String API_PATH = "/docbox-storage-service/api/storage/doc-types/v2/%s";

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private MockJeapOAuth2RestClientBuilderFactory mockRestClientBuilderFactory;
    @Autowired
    private DocBoxDocumentTypeRegistrationService docBoxDocumentTypeRegistrationService;
    @Autowired
    private PreziusDocumentTypeDtoFactory documentTypeDtoFactory;

    String documentTypeCreateToken;

    @BeforeEach
    void init(final @Autowired JwsBuilderFactory jwsBuilderFactory) {
        this.documentTypeCreateToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("docbox-client", JeapAuthenticationContext.SYS)
                                                        .withUserRoles("docbox_%prezius_@documenttype")
                                                        .build().serialize();
    }


    @Pact(provider = PROVIDER, consumer = CONSUMER)
    private RequestResponsePact requestCreateDocumentType(final PactDslWithProvider builder) throws JsonProcessingException {
        final String body = this.objectMapper.writeValueAsString(createDocTypeRegistrationDto());
        return builder
                .given("no document types are registered")
                .uponReceiving("A PUT request containing a document type registration with docTypeId '%s'".formatted(PreziusDocumentTypeEnum.APKZK.name()))
                .headers(HttpHeaders.AUTHORIZATION, "Bearer " + this.documentTypeCreateToken)
                .method("PUT")
                .path(API_PATH.formatted(PreziusDocumentTypeEnum.APKZK.name()))
                .body(body)
                .willRespondWith()
                .status(HttpStatus.CREATED.value())
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "requestCreateDocumentType")
    void testCreateDocumentType() {
        mockRestClientBuilderFactory.getAuthTokenProvider().setAuthToken(this.documentTypeCreateToken);
        assertDoesNotThrow(() -> this.docBoxDocumentTypeRegistrationService.registerDocType(PreziusDocumentTypeEnum.APKZK.name(), createDocTypeRegistrationDto()));
    }

    private DocTypeRegistrationDto createDocTypeRegistrationDto() {
        return documentTypeDtoFactory.createDto(PreziusDocumentTypeEnum.APKZK);
    }

}
