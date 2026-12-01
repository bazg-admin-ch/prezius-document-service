package ch.admin.bazg.prezius.document.application.implementation.createregistrationpdfsummarydocument;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetImageFromShabPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetRegistrationPort;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.application.services.RegistrationDocumentDataProvider;
import ch.admin.bazg.prezius.document.config.FeatureFlags;
import ch.admin.bazg.prezius.document.config.TestFeatureManagerProvider;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.core.context.FeatureContext;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static ch.admin.bazg.prezius.document.application.services.RegistrationDocumentLanguages.SUPPORTED_LANGUAGES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Profile("test")
@SpringBootTest(classes = {
        CreateRegistrationPdfSummaryDocumentHandler.class,
        RegistrationDocumentDataProvider.class,
        TestFeatureManagerProvider.class
})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class CreateRegistrationPdfSummaryDocumentHandlerIT {

    @MockitoBean
    private GetImageFromShabPort getImageFromShabPort;
    @MockitoBean
    private GetRegistrationPort getRegistrationPort;
    @MockitoBean
    private GetBusinessPartnerPort getBusinessPartnerPort;
    @MockitoBean
    private RenderAndUploadDocumentPort renderAndUploadDocumentPort;

    private final CreateRegistrationPdfSummaryDocumentHandler createRegistrationPdfSummaryDocumentHandler;
    private final RegistrationGenerator registrationGenerator = new RegistrationGenerator();

    @BeforeEach
    void setup() {
        FeatureContext.getFeatureManager().enable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
    }

    @Test
    void process_whenRegistrationExistsAndImageUrlIsFromShab_thenCreateFourDocumentsWithDownloadedImage() {
        final String registrationId = "registrationId";
        final String imageUrl = "https://www.shab.ch/static/marken/pv368.png";
        final byte[] imageBytes = "Image".getBytes(StandardCharsets.UTF_8);
        final Registration registration = registrationGenerator.generate(r -> r.registrationImageUrl(imageUrl).businessPartnerId(null));
        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);
        when(getImageFromShabPort.downloadImageAsBase64Bytes(imageUrl)).thenReturn(imageBytes);

        createRegistrationPdfSummaryDocumentHandler.process(registrationId);

        final var argumentCaptor = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.RegistrationDocumentInput.class);
        verify(renderAndUploadDocumentPort, times(4)).forRegistrationDocument(argumentCaptor.capture());
        verify(getImageFromShabPort).downloadImageAsBase64Bytes(imageUrl);
        assertThat(argumentCaptor.getAllValues()).hasSize(4);
        assertThat(argumentCaptor.getAllValues())
                .extracting(RenderAndUploadDocumentPort.RegistrationDocumentInput::locale)
                .containsExactlyInAnyOrderElementsOf(SUPPORTED_LANGUAGES);
        argumentCaptor.getAllValues().forEach(input -> {
            assertThat(input.registration()).isEqualTo(registration);
            assertThat(input.registrationImageAsBase64Bytes()).isEqualTo(imageBytes);
            assertThat(input.businessPartner().company().name()).isEqualTo(registration.businessPartnerName());
        });
    }

    @Test
    void process_whenRegistrationExistsAndImageUrlIsFromRegisterService_thenCreateFourDocumentsWithDownloadedImage() {
        final String registrationId = "registrationId";
        final String imageUrl = "http://localhost:8690/prezius-register/public-api/mark-images/RESPONSIBILITY_MARK/368";
        final byte[] imageBytes = "Image".getBytes(StandardCharsets.UTF_8);
        final Registration registration = registrationGenerator.generate(r -> r.registrationImageUrl(imageUrl));
        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);
        when(getRegistrationPort.downloadImage(imageUrl)).thenReturn(imageBytes);

        createRegistrationPdfSummaryDocumentHandler.process(registrationId);

        final var argumentCaptor = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.RegistrationDocumentInput.class);
        verify(getRegistrationPort).downloadImage(imageUrl);
        verify(getImageFromShabPort, never()).downloadImageAsBase64Bytes(any());
        verify(renderAndUploadDocumentPort, times(4)).forRegistrationDocument(argumentCaptor.capture());
        assertThat(argumentCaptor.getAllValues())
                .extracting(RenderAndUploadDocumentPort.RegistrationDocumentInput::registrationImageAsBase64Bytes)
                .containsOnly(imageBytes);
    }

    @Test
    void process_whenBusinessPartnerExists_thenUseBusinessPartnerForAllLanguages() {
        final String registrationId = "registrationId";
        final String businessPartnerId = "businessPartnerId";
        final Registration registration = registrationGenerator.generate(r -> r.businessPartnerId(businessPartnerId));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate().toBuilder()
                                                                            .id(businessPartnerId)
                                                                            .build();
        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);
        when(getBusinessPartnerPort.getById(businessPartnerId)).thenReturn(Optional.of(businessPartner));

        createRegistrationPdfSummaryDocumentHandler.process(registrationId);

        final var argumentCaptor = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.RegistrationDocumentInput.class);
        verify(renderAndUploadDocumentPort, times(4)).forRegistrationDocument(argumentCaptor.capture());
        assertThat(argumentCaptor.getAllValues())
                .extracting(RenderAndUploadDocumentPort.RegistrationDocumentInput::businessPartner)
                .containsOnly(businessPartner);
    }

    @Test
    void process_whenRegistrationDoesNotExist_thenThrowPreziusNotFoundException() {
        final String registrationId = "registrationId";
        when(getRegistrationPort.getById(registrationId)).thenThrow(PreziusNotFoundException.class);

        assertThrows(PreziusNotFoundException.class,
                     () -> createRegistrationPdfSummaryDocumentHandler.process(registrationId));

        verify(renderAndUploadDocumentPort, never()).forRegistrationDocument(any());
    }

    @Test
    void process_whenBegleitdokumenteFeatureFlagInactive_thenDoNotCreateDocuments() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);

        createRegistrationPdfSummaryDocumentHandler.process("registrationId");

        verify(getRegistrationPort, never()).getById(any());
        verify(renderAndUploadDocumentPort, never()).forRegistrationDocument(any());
    }
}
