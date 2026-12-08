package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto.DistributionChannel;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto.DocDto;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationChangeType;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import jakarta.xml.bind.JAXBContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import javax.xml.transform.stream.StreamSource;
import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.Base64;
import java.util.Locale;
import java.util.ResourceBundle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RenderDocboxDocumentRestAdapterTest {

    @Mock
    private RestClient restClient;
    @Mock
    private RestClient.RequestBodyUriSpec requestBodyUriSpec;
    @Mock
    private RestClient.RequestBodySpec requestBodySpec;
    @Mock
    private RestClient.ResponseSpec responseSpec;

    private RenderDocboxDocumentRestAdapter adapterUnderTest;

    @BeforeEach
    void setup() {
        final DocboxRestProperties docboxRestProperties = new DocboxRestProperties(
                "client-id",
                "http://example.com",
                DocucomSourceEnvironmentEnum.REFERENCE
        );
        adapterUnderTest = new RenderDocboxDocumentRestAdapter(restClient, docboxRestProperties, new ObjectMapper());
        when(restClient.put()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString(), any(), any())).thenReturn(requestBodySpec);
        when(requestBodySpec.body(any(Object.class))).thenReturn(requestBodySpec);
        when(requestBodySpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(Void.class)).thenReturn(null);
    }

    @Test
    void forCertificateDocument_whenCalled_thenCallsRestClient() {
        final Registration registration = new RegistrationGenerator().generate();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY);
        final String sourceId = "test-source-id";
        final var input = RenderAndUploadDocumentPort.CertificateDocumentInput.builder()
                                                                             .registration(registration)
                                                                             .businessPartner(businessPartner)
                                                                             .applicationType(ApplicationType.NEW_REGISTRATION)
                                                                             .registrationImageAsBase64Bytes(new byte[]{1, 2, 3})
                                                                             .locale(Locale.GERMAN)
                                                                             .sourceId(sourceId)
                                                                             .build();

        adapterUnderTest.forCertificateDocument(input);

        final var docDtoCaptor = ArgumentCaptor.forClass(DocDto.class);
        verify(restClient).put();
        verify(requestBodyUriSpec).uri(
                "/docbox-adapter-service/api/v1/documents/{doc-type-id}/{source-id}",
                PreziusDocumentTypeEnum.MBBLB.name(),
                sourceId
        );
        verify(requestBodySpec).body(docDtoCaptor.capture());
        verify(requestBodySpec).retrieve();
        verify(responseSpec).body(Void.class);
        assertThat(docDtoCaptor.getValue().getAuthorizationKeys()).containsExactly(businessPartner.id());
        assertThat(docDtoCaptor.getValue().getCorrelationId()).isEqualTo(registration.businessId());
        assertThat(docDtoCaptor.getValue().getDistributionChannel()).isEqualTo(DistributionChannel.ONLINE);
        assertThat(docDtoCaptor.getValue().getLanguage()).isEqualTo("DE");
        assertThat(docDtoCaptor.getValue().getRawDocument()).isNotBlank();
        assertThat(docDtoCaptor.getValue().getSourceCreatedAt()).isNotNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"de", "fr", "en", "it"})
    void forCertificateDocument_whenBusinessPartnerChanged_thenSendRecipientImageAndEventDateInXml(
            final String language) throws Exception {
        final var registration = new RegistrationGenerator().generate(r -> r.modifiedAt(LocalDate.of(2026, 1, 1)));
        final var businessPartner = BusinessPartnerGenerator.generate(BusinessPartner.BusinessPartnerType.COMPANY);
        final byte[] image = new byte[]{1, 2, 3};
        final var input = RenderAndUploadDocumentPort.CertificateDocumentInput.builder()
                .registration(registration).businessPartner(businessPartner)
                .changeType(RegistrationChangeType.BUSINESS_PARTNER_CHANGE).changeDate(LocalDate.of(2025, 9, 4))
                .registrationImageAsBase64Bytes(image).locale(Locale.forLanguageTag(language))
                .sourceId("250904-PMRM-DG-021194-123").build();

        adapterUnderTest.forCertificateDocument(input);

        final var captor = ArgumentCaptor.forClass(DocDto.class);
        verify(requestBodySpec).body(captor.capture());
        verify(requestBodyUriSpec).uri("/docbox-adapter-service/api/v1/documents/{doc-type-id}/{source-id}", "MBBLB", input.sourceId());
        final var dto = captor.getValue();
        assertThat(dto.getLanguage()).isEqualTo(language.toUpperCase(Locale.ROOT));
        assertThat(dto.getAuthorizationKeys()).containsExactly(businessPartner.id());
        assertThat(dto.getCorrelationId()).isEqualTo(registration.businessId());
        final byte[] xml = Base64.getDecoder().decode(dto.getRawDocument());
        final var docucom = JAXBContext.newInstance(DocucomType.class).createUnmarshaller()
                .unmarshal(new StreamSource(new ByteArrayInputStream(xml)), DocucomType.class).getValue();
        final var document = docucom.getOrder().getDocument();
        assertThat(document.getDocType()).isEqualTo("MBBLB");
        assertThat(document.getLanguage().value()).isEqualTo(language);
        assertThat(document.getRecipient().getName()).isEqualTo("CompanyName");
        assertThat(document.getRecipient().getStreet()).isEqualTo("Street");
        assertThat(document.getRecipient().getStreetNr()).isEqualTo("Number");
        assertThat(document.getRecipient().getPostalcode()).isEqualTo("ZipCode");
        assertThat(document.getRecipient().getCity()).isEqualTo("City");
        final var payload = document.getTopics().getPrezius().getRegistration();
        final var messages = ResourceBundle.getBundle("lang/messages", Locale.forLanguageTag(language));
        assertThat(payload.getCertification()).isEqualTo(messages.getString("registration.certification.BUSINESS_PARTNER_CHANGE"));
        assertThat(payload.getChangeOn()).isEqualTo("2025-09-04");
        assertThat(payload.getBusinessId()).isEqualTo(registration.businessId());
        assertThat(payload.getBusinessPartnerName()).isEqualTo("CompanyName");
        assertThat(payload.getBusinessPartnerAddressStreet()).isEqualTo("Street");
        assertThat(payload.getBusinessPartnerAddressNumber()).isEqualTo("Number");
        assertThat(payload.getBusinessPartnerAddressZipCode()).isEqualTo("ZipCode");
        assertThat(payload.getBusinessPartnerAddressCity()).isEqualTo("City");
        assertThat(payload.getRegistrationImageBase64()).isEqualTo(image);
        assertThat(payload.getAdditionalinfo()).isEmpty();
        assertThat(payload.getLinkRegistration()).isEqualTo(registration.registrationUrl());
    }
}
