package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class MockDocboxDocumentCreationRestAdapterTest {

    private final RegistrationGenerator registrationGenerator = new RegistrationGenerator();

    @Test
    void forCertificateDocument_whenCalled_thenDoNotThrowException() {
        final MockDocboxDocumentCreationRestAdapter adapterUnderTest = new MockDocboxDocumentCreationRestAdapter();
        final var input = RenderAndUploadDocumentPort.CertificateDocumentInput.builder()
                                                                             .registration(registrationGenerator.generate())
                                                                             .businessPartner(BusinessPartnerGenerator.generate())
                                                                             .registrationImageAsBase64Bytes(new byte[]{1, 2, 3})
                                                                             .locale(Locale.GERMAN)
                                                                             .sourceId("source-id")
                                                                             .applicationType(ApplicationType.NEW_REGISTRATION)
                                                                             .build();

        assertDoesNotThrow(() -> adapterUnderTest.forCertificateDocument(input));
    }
}
