package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto.DistributionChannel;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto.DocDto;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.Locale;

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
}
