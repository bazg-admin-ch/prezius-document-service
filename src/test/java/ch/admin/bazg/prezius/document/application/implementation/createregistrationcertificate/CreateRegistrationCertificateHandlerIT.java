package ch.admin.bazg.prezius.document.application.implementation.createregistrationcertificate;

import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.document.application.ports.out.GetApplicationPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetImageFromShabPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetRegistrationPort;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.application.services.RegistrationDocumentDataProvider;
import ch.admin.bazg.prezius.document.config.FeatureFlags;
import ch.admin.bazg.prezius.document.config.TestFeatureManagerProvider;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Profile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.core.context.FeatureContext;

import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Profile("test")
@SpringBootTest(classes = {
        CreateRegistrationCertificateHandler.class,
        RegistrationDocumentDataProvider.class,
        TestFeatureManagerProvider.class
})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class CreateRegistrationCertificateHandlerIT {

    @MockitoBean
    private GetImageFromShabPort getImageFromShabPort;
    @MockitoBean
    private GetRegistrationPort getRegistrationPort;
    @MockitoBean
    private GetApplicationPort getApplicationPort;
    @MockitoBean
    private GetBusinessPartnerPort getBusinessPartnerPort;
    @MockitoBean
    private RenderAndUploadDocumentPort renderAndUploadDocumentPort;

    private final CreateRegistrationCertificateHandler createRegistrationCertificateHandler;
    private final RegistrationGenerator registrationGenerator = new RegistrationGenerator();

    @BeforeEach
    void setup() {
        FeatureContext.getFeatureManager().enable(FeatureFlags.PREZIUS_3_0);
        FeatureContext.getFeatureManager().disable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
    }

    @Test
    void process_whenApplicationIdPresentAndBegleitdokumenteFeatureFlagActive_thenCreateCertificateWithoutRegistrationDocuments() {
        FeatureContext.getFeatureManager().enable(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE);
        final String registrationId = "registrationId";
        final String applicationId = UUID.randomUUID().toString();
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate().toBuilder()
                                                                        .id("1000131412")
                                                                        .correspondenceLanguage("it")
                                                                        .build();
        final Registration registration = registrationGenerator.generate(r -> r.registrationImageUrl(null)
                                                                               .businessPartnerId(businessPartner.id()));
        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);
        when(getBusinessPartnerPort.getById(businessPartner.id())).thenReturn(java.util.Optional.of(businessPartner));
        when(getApplicationPort.getApplicationType(UUID.fromString(applicationId))).thenReturn(ApplicationType.NEW_REGISTRATION);

        final LocalDate fixedDate = LocalDate.of(2025, 9, 4);
        try (MockedStatic<LocalDate> mockedLocalDate = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS)) {
            mockedLocalDate.when(LocalDate::now).thenReturn(fixedDate);
            createRegistrationCertificateHandler.process(registrationId, applicationId);
        }

        verify(renderAndUploadDocumentPort, never()).forRegistrationDocument(any());
        final var certificateCaptor = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.CertificateDocumentInput.class);
        verify(renderAndUploadDocumentPort).forCertificateDocument(certificateCaptor.capture());
        assertThat(certificateCaptor.getValue().businessPartner()).isEqualTo(businessPartner);
        assertThat(certificateCaptor.getValue().applicationType()).isEqualTo(ApplicationType.NEW_REGISTRATION);
        assertThat(certificateCaptor.getValue().locale()).isEqualTo(Locale.ITALIAN);
        assertThat(certificateCaptor.getValue().sourceId())
                .startsWith("250904-PM%s-DI-021194-".formatted(registration.detailType().getCode()));
    }

    @Test
    void process_whenBegleitdokumenteFeatureFlagInactive_thenCreateFourRegistrationDocuments() {
        final String registrationId = "registrationId";
        final Registration registration = registrationGenerator.generate(r -> r.registrationImageUrl(null).businessPartnerId(null));
        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);

        createRegistrationCertificateHandler.process(registrationId, null);

        verify(renderAndUploadDocumentPort, times(4)).forRegistrationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forCertificateDocument(any());
    }

    @Test
    void process_whenRegistrationDoesNotExist_thenThrowPreziusNotFoundException() {
        final String registrationId = "registrationId";
        when(getRegistrationPort.getById(registrationId)).thenThrow(PreziusNotFoundException.class);

        assertThrows(PreziusNotFoundException.class,
                     () -> createRegistrationCertificateHandler.process(registrationId, null));

        verify(renderAndUploadDocumentPort, never()).forRegistrationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forCertificateDocument(any());
    }

    @Test
    void process_whenApplicationIdIsBlank_thenDoNotCreateCertificate() {
        final String registrationId = "registrationId";
        final Registration registration = registrationGenerator.generate(r -> r.registrationImageUrl(null).businessPartnerId(null));
        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);

        createRegistrationCertificateHandler.process(registrationId, "   ");

        verify(renderAndUploadDocumentPort, times(4)).forRegistrationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forCertificateDocument(any());
        verify(getApplicationPort, never()).getApplicationType(any());
    }

    @Test
    void process_whenBusinessPartnerIsMissing_thenDoNotCreateCertificate() {
        final String registrationId = "registrationId";
        final String applicationId = UUID.randomUUID().toString();
        final Registration registration = registrationGenerator.generate(r -> r.registrationImageUrl(null));
        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);
        when(getBusinessPartnerPort.getById(registration.businessPartnerId())).thenReturn(java.util.Optional.empty());

        createRegistrationCertificateHandler.process(registrationId, applicationId);

        verify(renderAndUploadDocumentPort, times(4)).forRegistrationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forCertificateDocument(any());
        verify(getApplicationPort, never()).getApplicationType(any());
    }

    @Test
    void process_whenPrezius3_0FeatureFlagDisabled_thenDoNotCreateCertificate() {
        FeatureContext.getFeatureManager().disable(FeatureFlags.PREZIUS_3_0);
        final String registrationId = "registrationId";
        final String applicationId = UUID.randomUUID().toString();
        final Registration registration = registrationGenerator.generate(r -> r.registrationImageUrl(null).businessPartnerId(null));
        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);

        createRegistrationCertificateHandler.process(registrationId, applicationId);

        verify(renderAndUploadDocumentPort, times(4)).forRegistrationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forCertificateDocument(any());
        verify(getApplicationPort, never()).getApplicationType(any());
    }
}
