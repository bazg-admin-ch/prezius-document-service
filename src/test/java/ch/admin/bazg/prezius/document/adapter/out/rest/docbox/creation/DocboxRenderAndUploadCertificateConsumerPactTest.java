package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.creation;

import au.com.dius.pact.consumer.dsl.PactBuilder;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories.CertificateDocumentCreationFactory;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationChangeType;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import ch.admin.bazg.prezius.document.services.DocumentUtils;
import ch.admin.bazg.prezius.document.testenvironment.PactConsumerBaseTest;
import ch.admin.bit.jeap.security.resource.token.JeapAuthenticationContext;
import ch.admin.bit.jeap.security.test.client.MockJeapOAuth2RestClientBuilderFactory;
import ch.admin.bit.jeap.security.test.jws.JwsBuilderFactory;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;

import java.time.LocalDate;
import java.util.Locale;

import static au.com.dius.pact.consumer.dsl.LambdaDsl.newJsonBody;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@PactTestFor(pactVersion = PactSpecVersion.V4, providerName = "bazg-docbox-adapter-service")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class DocboxRenderAndUploadCertificateConsumerPactTest extends PactConsumerBaseTest {
    private static final String SOURCE_ID = "250904-PMRM-DF-021194-123";
    private static final String BP_ID = "1000037840";
    private final MockJeapOAuth2RestClientBuilderFactory mockRestClientBuilderFactory;
    private final RenderAndUploadDocumentPort renderAndUploadDocumentPort;
    private String documentCreateToken;

    @BeforeEach
    void init(@Autowired final JwsBuilderFactory jwsBuilderFactory) {
        documentCreateToken = jwsBuilderFactory.createValidForFixedLongPeriodBuilder("docbox-client", JeapAuthenticationContext.SYS)
                .withUserRoles("docbox_%prezius_@document").build().serialize();
    }

    @Pact(provider = "bazg-docbox-adapter-service", consumer = "bazg-prezius-document-service")
    V4Pact createBusinessPartnerChangeCertificate(final PactBuilder builder) {
        final var input = certificateInput();
        final var factory = new CertificateDocumentCreationFactory(input.registration(), input.businessPartner(), null,
                input.registrationImageAsBase64Bytes(), input.locale(), input.sourceId(), DocucomSourceEnvironmentEnum.REFERENCE,
                input.changeType(), input.changeDate());
        final String rawDocument = DocumentUtils.getBase64EncodedRawDocument(factory.createDocucomType());
        return builder.given("the document type ${documentType} of tenant ${tenant} is registered", "documentType", "MBBLB", "tenant", "prezius")
                .expectsToReceiveHttpInteraction("A PUT request for an MBBLB business partner change certificate", interaction -> interaction
                        .withRequest(request -> request
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + documentCreateToken)
                                .method("PUT")
                                .path("/docbox-adapter-service/api/v1/documents/MBBLB/" + SOURCE_ID)
                                .body(newJsonBody(body -> body
                                        .nullValue("accessCode")
                                        .stringValue("correlationId", "PMRM-021194")
                                        .stringValue("distributionChannel", "ONLINE")
                                        .stringValue("language", "FR")
                                        .stringType("rawDocument", rawDocument)
                                        .stringType("sourceCreatedAt", "2025-09-04T12:00:00Z")
                                        .array("authorizationKeys", keys -> keys.stringValue(BP_ID))).build()))
                        .willRespondWith(response -> response.status(202)))
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "createBusinessPartnerChangeCertificate")
    void forCertificateDocument_whenBusinessPartnerChanged_thenUploadWithPartnerAuthorizationAndEventBasedSourceId() {
        mockRestClientBuilderFactory.getAuthTokenProvider().setAuthToken(documentCreateToken);
        assertDoesNotThrow(() -> renderAndUploadDocumentPort.forCertificateDocument(certificateInput()));
    }

    private static RenderAndUploadDocumentPort.CertificateDocumentInput certificateInput() {
        return RenderAndUploadDocumentPort.CertificateDocumentInput.builder()
                .registration(new RegistrationGenerator().generate())
                .businessPartner(BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY).toBuilder().id(BP_ID).build())
                .registrationImageAsBase64Bytes(new byte[]{1, 2, 3})
                .locale(Locale.FRENCH).sourceId(SOURCE_ID)
                .changeType(RegistrationChangeType.BUSINESS_PARTNER_CHANGE).changeDate(LocalDate.of(2025, 9, 4))
                .build();
    }
}
