package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.document.application.ports.out.UploadDocumentPort;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class UploadDocboxDocumentRestAdapterTest {

    @Test
    void whenAdditionalRegistrationDocuments_thenUploadMbaabDocumentToDocbox() {
        final RestClient.Builder restClientBuilder = RestClient.builder().baseUrl("https://docbox.example");
        final MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        final UploadDocboxDocumentRestAdapter adapterUnderTest = new UploadDocboxDocumentRestAdapter(restClientBuilder.build());
        final byte[] fileContent = "registration document".getBytes(StandardCharsets.UTF_8);
        final UploadDocumentPort.Input input = new UploadDocumentPort.Input(
                DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS, ControlOffice.ZEMK,
                "business-partner-id", null,
                "file-id", "registration-business-id",
                fileContent, "DE"
        );

        server.expect(once(), requestTo("https://docbox.example/docbox-adapter-service/api/v1/customer-documents/MBAAB/file-id"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.correlationId").value("registration-business-id"))
                .andExpect(jsonPath("$.authorizationKeys[0]").value("business-partner-id"))
                .andExpect(jsonPath("$.customerDocument").value(Base64.getEncoder().encodeToString(fileContent)))
                .andRespond(withSuccess());

        adapterUnderTest.upload(input);

        server.verify();
    }
}
