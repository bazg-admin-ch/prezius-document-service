package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.creation;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBillingGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import ch.admin.bazg.prezius.document.testenvironment.PactConsumerBaseTest;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.platform.commons.annotation.Testable;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-docbox-adapter-service")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class DocboxRenderAndUploadAnalysisCostSummaryConsumerPactTest extends PactConsumerBaseTest {

    private static final String CONSUMER = "bazg-prezius-document-service";
    private static final String PROVIDER = "bazg-docbox-adapter-service";
    private static final String DOCUMENT_API_PATH = "/docbox-adapter-service/api/v1/documents/%s/%s";
    private static final String SOURCE_ID = "order-business-id";
    private static final String TENANT = "prezius";
    private static final PreziusDocumentTypeEnum DOCUMENT_TYPE = PreziusDocumentTypeEnum.APKZB;
    private static final String COMPANY_ID = "1000037840";
    private static final ZonedDateTime ZONE_DATE_TIME = ZonedDateTime.of(2025, 4, 7, 11, 0, 0, 0, ZoneId.systemDefault());

    private String documentCreateToken;


    @SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
    private final MockJeapOAuth2RestClientBuilderFactory mockRestClientBuilderFactory;

    private final RenderAndUploadDocumentPort renderAndUploadDocumentPort;
    private final AnalysisBillingGenerator analysisBillingGenerator = new AnalysisBillingGenerator();

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        this.documentCreateToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("docbox-client", JeapAuthenticationContext.SYS)
                                                    .withUserRoles("docbox_%prezius_@document")
                                                    .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    @Testable
    V4Pact createAnalysisCostSummaryDocument(final PactBuilder builder) {
        final String path = DOCUMENT_API_PATH.formatted(DOCUMENT_TYPE.name(), SOURCE_ID);
        return builder
                .given("the document type ${documentType} of tenant ${tenant} is registered", "documentType", DOCUMENT_TYPE.name(), "tenant", TENANT)
                .expectsToReceiveHttpInteraction("A PUT request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                                                         .withRequest(httpRequestBuilder -> httpRequestBuilder
                                                                 .header(HttpHeaders.AUTHORIZATION, "Bearer " + documentCreateToken)
                                                                 .method(HttpMethod.PUT.name())
                                                                 .path(path)
                                                                 .body(newJsonBody(body -> body
                                                                                           .stringValue("accessCode", null)
                                                                                           .stringValue("correlationId", SOURCE_ID)
                                                                                           .stringValue("distributionChannel", "ONLINE")
                                                                                           .stringValue("language", "IT")
                                                                                           .stringType("rawDocument")
                                                                                           .stringType("sourceCreatedAt", ZONE_DATE_TIME.toString())
                                                                                           .array("authorizationKeys", a -> a
                                                                                                   .stringValue(COMPANY_ID))
                                                                                  ).build()))
                                                         .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                                                 .status(HttpStatus.ACCEPTED.value()))
                                                )
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "createAnalysisCostSummaryDocument")
    void create_whenInputCorrect_thenCreateCorrectRequest() {
        mockRestClientBuilderFactory.getAuthTokenProvider().setAuthToken(documentCreateToken);
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY).toBuilder().id(COMPANY_ID).correspondenceLanguage("IT").build();
        final var input = RenderAndUploadDocumentPort.AnalysisCostSummaryDocumentInput.builder()
                                                                                      .businessPartner(businessPartner)
                                                                                      .intermediaryBusinessPartner(null)
                                                                                      .billingDetails(analysisBillingGenerator.generate())
                                                                                      .build();

        try (final MockedStatic<ZonedDateTime> mockZoneDateTime = Mockito.mockStatic(ZonedDateTime.class, Mockito.CALLS_REAL_METHODS)) {
            mockZoneDateTime.when(ZonedDateTime::now).thenReturn(ZONE_DATE_TIME);
            assertDoesNotThrow(() -> renderAndUploadDocumentPort.forAnalysisCostSummaryDocument(input));
        }
    }
}
