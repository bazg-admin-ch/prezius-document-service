package ch.admin.bazg.prezius.document.adapter.out.rest.datahub;

import au.com.dius.pact.consumer.dsl.PactDslJsonArray;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit.MockServerConfig;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.testenvironment.mocks.ITMockConfiguration;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.client.configuration.JeapOAuth2IntegrationTestClientConfiguration;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;

import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.MOCK_NOTIFICATION;
import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.TEST_PROFIL;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings({"ConstantConditions", "SpringJavaInjectionPointsAutowiringInspection"})
@ActiveProfiles({TEST_PROFIL, MOCK_NOTIFICATION})
@SpringBootTest(
        classes = ITMockConfiguration.class,
        properties = {
                "logging.level.au.com.dius.pact=DEBUG"
        }
)
@ExtendWith(PactConsumerTestExt.class)
@Import({JeapOAuth2IntegrationTestClientConfiguration.class})
@MockServerConfig(hostInterface = "localhost", port = "9999")
class BusinessPartnerPactConsumerTest {

    private static final String CONSUMER = "bazg-prezius-document-service";
    private static final String PROVIDER = "bazg-datahub-businesspartner-service";
    private static final String API_PATH = "/api/v4/businesspartner/";

    private final String bpPersonId = "1000037814";
    private final String bpCompanyId = "1000037840";

    @Autowired
    private GetBusinessPartnerPort getBusinessPartnerPort;
    @Autowired
    private MockJeapOAuth2RestClientBuilderFactory mockRestClientBuilderFactory;

    private String datahubToken;

    @BeforeEach
    void init(final @Autowired JwsBuilderFactory jwsBuilderFactory) {
        datahubToken = jwsBuilderFactory
                .createValidForFixedLongPeriodBuilder("prezius-client", JeapAuthenticationContext.SYS)
                .withUserRoles("DATAHUB_BUSINESSPARTNER_READ")
                .build()
                .serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    private RequestResponsePact getBpByIdForPersonType(final PactDslWithProvider builder) {
        return builder.
                given("the person businesspartner 'John Doe' with bpId ${businesspartner-id} exists").
                uponReceiving("A POST request to " + API_PATH).
                path(API_PATH).
                method("POST").
                body(
                        new PactDslJsonArray()
                                .stringValue(bpPersonId)
                                .asArray()
                    ).
                headers(HttpHeaders.AUTHORIZATION, "Bearer " + datahubToken).
                headers("Content-Type", "application/json").
                willRespondWith().
                status(200).
                matchHeader("Content-Type", "application/json", "application/json").
                body(
                        new PactDslJsonArray()
                                .object()
                                .stringValue("businessPartnerType", "1")
                                .stringValue("id", bpPersonId)
                                .object("person")
                                .stringValue("firstName", "John")
                                .stringValue("lastName", "Doe")
                                .closeObject()
                                .closeObject()
                                .asArray()
                    ).toPact();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    private RequestResponsePact getBpByIdForCompanyType(final PactDslWithProvider builder) {
        return builder.
                given("the company businesspartner 'DemoCompany' with bpId ${businesspartner-id} exists").
                uponReceiving("A POST request to " + API_PATH).
                path(API_PATH).
                method("POST").
                body(
                        new PactDslJsonArray()
                                .stringValue(bpCompanyId)
                                .asArray()
                    ).
                headers(HttpHeaders.AUTHORIZATION, "Bearer " + datahubToken).
                headers("Content-Type", "application/json").
                willRespondWith().
                status(200).
                matchHeader("Content-Type", "application/json", "application/json").
                body(
                        new PactDslJsonArray()
                                .object()
                                .stringValue("businessPartnerType", "2")
                                .stringValue("id", bpCompanyId)
                                .stringValue("correspondenceLanguage", "DE")
                                .object("company")
                                .stringValue("name", "DemoCompany")
                                .closeObject()
                                .object("address")
                                .stringValue("street", "Poststrasse")
                                .stringValue("number", "6")
                                .stringValue("zipCode", "6302")
                                .stringValue("city", "Zug")
                                .stringValue("country", "CH")
                                .closeObject()
                                .closeObject()
                                .asArray()
                    ).toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getBpByIdForPersonType")
    void testBusinessPartnerForPersonType() {
        this.mockRestClientBuilderFactory.getAuthTokenProvider().setAuthToken(this.datahubToken);
        assertTrue(this.getBusinessPartnerPort.getById(this.bpPersonId).isPresent());
    }

    @Test
    @PactTestFor(pactMethod = "getBpByIdForCompanyType")
    void getById_whenCompanyHasCorrespondenceLanguageAndAddress_thenReturnCertificateRecipientData() {
        this.mockRestClientBuilderFactory.getAuthTokenProvider().setAuthToken(this.datahubToken);
        final var businessPartner = getBusinessPartnerPort.getById(bpCompanyId).orElseThrow();
        assertThat(businessPartner.company().name()).isEqualTo("DemoCompany");
        assertThat(businessPartner.correspondenceLanguage()).isEqualTo("DE");
        assertThat(businessPartner.address().street()).isEqualTo("Poststrasse");
        assertThat(businessPartner.address().number()).isEqualTo("6");
        assertThat(businessPartner.address().zipCode()).isEqualTo("6302");
        assertThat(businessPartner.address().city()).isEqualTo("Zug");
        assertThat(businessPartner.address().country()).isEqualTo("CH");
    }
}
