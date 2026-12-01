package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.register;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationStatus;
import ch.admin.bazg.prezius.document.testenvironment.PactConsumerBaseTest;
import ch.admin.bit.jeap.security.resource.semanticAuthentication.SemanticApplicationRole;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.UUID;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static org.assertj.core.api.Assertions.assertThat;

@SuppressWarnings({"ConstantConditions", "SpringJavaInjectionPointsAutowiringInspection"})
@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-prezius-register-scs")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class PreziusRegisterRestApiConsumerPactTest extends PactConsumerBaseTest {

    private static final String CONSUMER = "bazg-prezius-document-service";
    private static final String PROVIDER = "bazg-prezius-register-scs";
    private static final String API_PATH = "/prezius-register";
    private static final UUID REGISTRATION_ID = UUID.fromString("c24b0d48-b159-4c8a-8b18-ede81cee3752");
    private final PreziusRegisterRestApiAdapter preziusRegisterRestApiAdapter;
    private final MockJeapOAuth2RestClientBuilderFactory mockRestClientBuilderFactory;

    private String registrationReadToken;

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        final SemanticApplicationRole semanticApplicationRoleRegistrationRead = SemanticApplicationRole.builder()
                                                                                                       .system("prezius")
                                                                                                       .resource("registration")
                                                                                                       .operation("read")
                                                                                                       .build();

        this.registrationReadToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("prezius-client", JeapAuthenticationContext.SYS)
                                                      .withUserRoles(semanticApplicationRoleRegistrationRead)
                                                      .build().serialize();
    }

    @Pact(provider = PROVIDER, consumer = CONSUMER)
    V4Pact getById(final PactBuilder builder) {
        final String path = API_PATH + "/public-api/registrations/" + REGISTRATION_ID;

        return builder
                .given("A markRegistration with id c24b0d48-b159-4c8a-8b18-ede81cee3752 is present")
                .expectsToReceiveHttpInteraction("A GET request to " + path, httpInteractionBuilder -> httpInteractionBuilder
                                                         .withRequest(httpRequestBuilder -> httpRequestBuilder
                                                                 .header(HttpHeaders.AUTHORIZATION, "Bearer " + registrationReadToken)
                                                                 .method(HttpMethod.GET.name())
                                                                 .path(path))
                                                         .willRespondWith(httpResponseBuilder -> httpResponseBuilder
                                                                                  .status(200)
                                                                                  .header("content-type", "application/json")
                                                                                  .body(newJsonBody(body -> body
                                                                                                            .uuid("id", REGISTRATION_ID)
                                                                                                            .stringValue("businessId", "PMRM-000368")
                                                                                                            .uuid("documentIdEn", UUID.fromString("0197ca4f-c118-7322-9a07-810ac4cdb11d"))
                                                                                                            .uuid("documentIdDe", UUID.fromString("0197ca4f-c118-7cfa-9ab1-bf1ef0cac5a6"))
                                                                                                            .uuid("documentIdFr", UUID.fromString("0197ca4f-c118-7c02-b8a4-c1ac35f51ce1"))
                                                                                                            .uuid("documentIdIt", UUID.fromString("0197ca4f-c118-71d3-bb09-a38880dac51a"))
                                                                                                            .stringValue("businessPartnerName", "Test BP")
                                                                                                            .stringValue("businessPartnerStreet", "Rue Rue du soleil la Rochette 1b")
                                                                                                            .stringValue("businessPartnerZipCode", "1234")
                                                                                                            .stringValue("businessPartnerCity", "Genève")
                                                                                                            .date("registeredOn", LocalDate.of(2025, 6, 1).toString())
                                                                                                            .date("lastRenewalOn", LocalDate.of(2025, 6, 1).toString())
                                                                                                            .datetime("modifiedAt", "yyyy-MM-dd'T'HH:mm:ss.SSSSSS", ZonedDateTime.of(2025, 6, 1, 0, 0, 0, 123456000, ZoneOffset.UTC))
                                                                                                            .stringValue("status", "ACTIVE")
                                                                                                            .stringType("registrationImageUrl", "http://localhost:8690/prezius-register/public-api/mark-images/RESPONSIBILITY_MARK/368")
                                                                                                            .stringValue("registrationUrl", "http://localhost:4290/views/mark-registrations/" + REGISTRATION_ID)
                                                                                                   ).build())
                                                                         )
                                                )
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getById")
    void whenRegistrationExists_thenReturn() {
        mockRestClientBuilderFactory.getAuthTokenProvider().setAuthToken(registrationReadToken);

        final Registration registration = preziusRegisterRestApiAdapter.getById(REGISTRATION_ID.toString());

        assertThat(registration).isNotNull();
        assertThat(registration.id()).isEqualTo(REGISTRATION_ID);
        assertThat(registration.businessId()).isEqualTo("PMRM-000368");
        assertThat(registration.documentIdEn()).isEqualTo(UUID.fromString("0197ca4f-c118-7322-9a07-810ac4cdb11d"));
        assertThat(registration.documentIdDe()).isEqualTo(UUID.fromString("0197ca4f-c118-7cfa-9ab1-bf1ef0cac5a6"));
        assertThat(registration.documentIdFr()).isEqualTo(UUID.fromString("0197ca4f-c118-7c02-b8a4-c1ac35f51ce1"));
        assertThat(registration.documentIdIt()).isEqualTo(UUID.fromString("0197ca4f-c118-71d3-bb09-a38880dac51a"));
        assertThat(registration.businessPartnerName()).isEqualTo("Test BP");
        assertThat(registration.businessPartnerStreet()).isEqualTo("Rue Rue du soleil la Rochette 1b");
        assertThat(registration.businessPartnerZipCode()).isEqualTo("1234");
        assertThat(registration.businessPartnerCity()).isEqualTo("Genève");
        assertThat(registration.registeredOn()).isEqualTo(LocalDate.of(2025, 6, 1));
        assertThat(registration.lastRenewalOn()).isEqualTo(LocalDate.of(2025, 6, 1));
        assertThat(registration.deletedOn()).isNull();
        assertThat(registration.modifiedAt()).isEqualTo(LocalDate.of(2025, 6, 1));
        assertThat(registration.status()).isEqualTo(RegistrationStatus.ACTIVE);
        assertThat(registration.registrationImageUrl()).isEqualTo("http://localhost:8690/prezius-register/public-api/mark-images/RESPONSIBILITY_MARK/368");
        assertThat(registration.registrationUrl()).isEqualTo("http://localhost:4290/views/mark-registrations/" + REGISTRATION_ID);
    }
}
