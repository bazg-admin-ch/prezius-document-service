package ch.admin.bazg.prezius.document.application.implementation.createregistrationcertificate;

import ch.admin.bazg.prezius.document.application.ports.out.GetApplicationPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetImageFromShabPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetRegistrationPort;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.application.services.RegistrationDocumentDataProvider;
import ch.admin.bazg.prezius.document.config.FeatureFlags;
import ch.admin.bazg.prezius.document.config.TestFeatureManagerProvider;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationCertificateRequest;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationChangeType;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.togglz.core.context.FeatureContext;
import org.togglz.core.repository.FeatureState;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = {CreateRegistrationCertificateHandler.class, RegistrationDocumentDataProvider.class,
        TestFeatureManagerProvider.class})
class BusinessPartnerChangeCertificateHandlerIT {
    private static final String REGISTRATION_ID = "registration-id";
    private static final String PARTNER_ID = "1000131412";
    private static final String APPLICATION_ID = "00000000-0000-0000-0000-000000000001";
    private static final LocalDate CHANGE_DATE = LocalDate.of(2025, 9, 4);

    @Autowired
    private CreateRegistrationCertificateHandler handlerUnderTest;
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

    @BeforeEach
    void enableCertificatesAndAccompanyingDocuments() {
        FeatureContext.getFeatureManager().setFeatureState(new FeatureState(FeatureFlags.PREZIUS_3_0, true));
        FeatureContext.getFeatureManager().setFeatureState(new FeatureState(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE, true));
    }

    @Test
    void process_whenPartnerAddressChangesWithoutApplication_thenCreateFrenchCertificateWithChangeDate() {
        final var registration = new RegistrationGenerator().generate(r -> r.businessPartnerId(PARTNER_ID)
                .registrationImageUrl("https://register/image").modifiedAt(LocalDate.of(2026, 1, 1)));
        final var frenchPartner = BusinessPartnerGenerator.generate().toBuilder().correspondenceLanguage("FR").build();
        final byte[] image = new byte[]{1, 2, 3};
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registration);
        when(getRegistrationPort.downloadImage("https://register/image")).thenReturn(image);
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(frenchPartner));

        handlerUnderTest.process(partnerChange());

        final var certificate = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.CertificateDocumentInput.class);
        verify(renderAndUploadDocumentPort).forCertificateDocument(certificate.capture());
        assertThat(certificate.getValue().registration()).isEqualTo(registration);
        assertThat(certificate.getValue().businessPartner()).isEqualTo(frenchPartner);
        assertThat(certificate.getValue().registrationImageAsBase64Bytes()).isEqualTo(image);
        assertThat(certificate.getValue().locale()).isEqualTo(Locale.FRENCH);
        assertThat(certificate.getValue().changeType()).isEqualTo(RegistrationChangeType.BUSINESS_PARTNER_CHANGE);
        assertThat(certificate.getValue().applicationType()).isNull();
        assertThat(certificate.getValue().changeDate()).isEqualTo(LocalDate.of(2025, 9, 4));
        assertThat(certificate.getValue().sourceId()).matches("250904-PMRM-DF-021194-\\d{3}");
        verify(renderAndUploadDocumentPort, never()).forRegistrationDocument(any());
        verifyNoInteractions(getApplicationPort, getImageFromShabPort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = APPLICATION_ID)
    void process_whenPrezius3Disabled_thenSkipCertificateAndApplicationLookup(final String applicationId) {
        FeatureContext.getFeatureManager().setFeatureState(new FeatureState(FeatureFlags.PREZIUS_3_0, false));
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(BusinessPartnerGenerator.generate()));
        final var request = new RegistrationCertificateRequest(REGISTRATION_ID, applicationId,
                RegistrationChangeType.BUSINESS_PARTNER_CHANGE, CHANGE_DATE, "certificate-request-1");

        handlerUnderTest.process(request);

        verifyNoInteractions(renderAndUploadDocumentPort, getApplicationPort);
    }

    @ParameterizedTest
    @NullSource
    @EnumSource(RegistrationChangeType.class)
    void process_whenApplicationProvided_thenUseApplicationCertificateRegardlessOfChangeReason(final RegistrationChangeType reason) {
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(BusinessPartnerGenerator.generate()));
        when(getApplicationPort.getApplicationType(UUID.fromString(APPLICATION_ID))).thenReturn(ApplicationType.RENEWAL);
        final var request = new RegistrationCertificateRequest(REGISTRATION_ID, APPLICATION_ID, reason,
                CHANGE_DATE, "certificate-request-1");

        handlerUnderTest.process(request);

        final var certificate = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.CertificateDocumentInput.class);
        verify(renderAndUploadDocumentPort).forCertificateDocument(certificate.capture());
        assertThat(certificate.getValue().applicationType()).isEqualTo(ApplicationType.RENEWAL);
        assertThat(certificate.getValue().changeType()).isNull();
        assertThat(certificate.getValue().changeDate()).isNull();
        verify(getApplicationPort).getApplicationType(UUID.fromString(APPLICATION_ID));
    }

    @Test
    void process_whenGenericUpdateWithoutApplication_thenSkipCertificate() {
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(BusinessPartnerGenerator.generate()));
        final var legacyUpdate = new RegistrationCertificateRequest(REGISTRATION_ID, null, null, CHANGE_DATE, "legacy-request");

        handlerUnderTest.process(legacyUpdate);

        verifyNoInteractions(renderAndUploadDocumentPort, getApplicationPort);
    }

    @ParameterizedTest
    @EnumSource(value = RegistrationChangeType.class, names = {"RENEWAL", "DELETION"})
    void process_whenRenewalOrDeletionHasNoApplication_thenSkipCertificate(final RegistrationChangeType reason) {
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(BusinessPartnerGenerator.generate()));
        final var request = new RegistrationCertificateRequest(REGISTRATION_ID, null, reason, CHANGE_DATE, "certificate-request-1");

        handlerUnderTest.process(request);

        verifyNoInteractions(renderAndUploadDocumentPort, getApplicationPort);
    }

    @Test
    void process_whenAccompanyingDocumentsDisabled_thenCreateLegacySummariesAlongsideChangeCertificate() {
        FeatureContext.getFeatureManager().setFeatureState(new FeatureState(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE, false));
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(BusinessPartnerGenerator.generate()));

        handlerUnderTest.process(partnerChange());

        verify(renderAndUploadDocumentPort, times(4)).forRegistrationDocument(any());
        verify(renderAndUploadDocumentPort).forCertificateDocument(any());
        verifyNoInteractions(getApplicationPort);
    }

    @Test
    void process_whenBothFeaturesDisabled_thenStillCreateLegacySummaries() {
        FeatureContext.getFeatureManager().setFeatureState(new FeatureState(FeatureFlags.PREZIUS_3_0, false));
        FeatureContext.getFeatureManager().setFeatureState(new FeatureState(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE, false));
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(BusinessPartnerGenerator.generate()));

        handlerUnderTest.process(partnerChange());

        verify(renderAndUploadDocumentPort, times(4)).forRegistrationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forCertificateDocument(any());
        verifyNoInteractions(getApplicationPort);
    }

    @ParameterizedTest
    @CsvSource(value = {"de,de,DG", "FR,fr,DF", "en,en,DE", "it,it,DI", "NULL,de,DG", "'',de,DG", "es,de,DG"}, nullValues = "NULL")
    void process_whenPartnerSpecifiesLanguage_thenUseSupportedLanguageOrDefaultToGerman(
            final String correspondenceLanguage, final String expectedLanguage, final String idLanguage) {
        final var partner = BusinessPartnerGenerator.generate().toBuilder().correspondenceLanguage(correspondenceLanguage).build();
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(partner));

        handlerUnderTest.process(partnerChange());

        final var certificate = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.CertificateDocumentInput.class);
        verify(renderAndUploadDocumentPort).forCertificateDocument(certificate.capture());
        assertThat(certificate.getValue().locale()).isEqualTo(Locale.forLanguageTag(expectedLanguage));
        assertThat(certificate.getValue().sourceId()).matches("250904-PMRM-" + idLanguage + "-021194-\\d{3}");
    }

    @Test
    void process_whenRetriedOnAnotherDay_thenKeepSourceIdAndCaseDate() {
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(BusinessPartnerGenerator.generate()));
        final LocalDate firstDay = LocalDate.of(2025, 10, 1);
        final LocalDate retryDay = LocalDate.of(2026, 2, 1);

        try (final var dateMock = Mockito.mockStatic(LocalDate.class, Mockito.CALLS_REAL_METHODS)) {
            dateMock.when(LocalDate::now).thenReturn(firstDay);
            handlerUnderTest.process(partnerChange());
            dateMock.when(LocalDate::now).thenReturn(retryDay);
            handlerUnderTest.process(partnerChange());
        }

        final var certificate = ArgumentCaptor.forClass(RenderAndUploadDocumentPort.CertificateDocumentInput.class);
        verify(renderAndUploadDocumentPort, times(2)).forCertificateDocument(certificate.capture());
        final var firstAttempt = certificate.getAllValues().getFirst();
        final var retry = certificate.getAllValues().getLast();
        assertThat(retry.sourceId()).isEqualTo(firstAttempt.sourceId());
        assertThat(firstAttempt.changeDate()).isEqualTo(LocalDate.of(2025, 9, 4));
        assertThat(retry.changeDate()).isEqualTo(firstAttempt.changeDate());
        verifyNoInteractions(getApplicationPort);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void process_whenApplicationIdBlank_thenCreateChangeCertificateWithoutApplicationLookup(final String applicationId) {
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(BusinessPartnerGenerator.generate()));
        final var request = new RegistrationCertificateRequest(REGISTRATION_ID, applicationId,
                RegistrationChangeType.BUSINESS_PARTNER_CHANGE, CHANGE_DATE, "certificate-request-1");

        handlerUnderTest.process(request);

        verify(renderAndUploadDocumentPort).forCertificateDocument(any());
        verifyNoInteractions(getApplicationPort);
    }

    @Test
    void process_whenBusinessPartnerMissing_thenKeepLegacySummariesAndSkipCertificate() {
        FeatureContext.getFeatureManager().setFeatureState(new FeatureState(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE, false));
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.empty());

        handlerUnderTest.process(partnerChange());

        verify(renderAndUploadDocumentPort, times(4)).forRegistrationDocument(any());
        verify(renderAndUploadDocumentPort, never()).forCertificateDocument(any());
        verifyNoInteractions(getApplicationPort);
    }

    @Test
    void process_whenBusinessPartnerReadFails_thenPropagateWithoutRendering() {
        FeatureContext.getFeatureManager().setFeatureState(new FeatureState(FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE, false));
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenThrow(new IllegalStateException("datahub unavailable"));

        assertThatThrownBy(() -> handlerUnderTest.process(partnerChange()))
                .isInstanceOf(IllegalStateException.class).hasMessage("datahub unavailable");

        verifyNoInteractions(renderAndUploadDocumentPort, getApplicationPort);
    }

    @Test
    void process_whenRenderingFails_thenPropagateForRetry() {
        when(getRegistrationPort.getById(REGISTRATION_ID)).thenReturn(registrationWithoutImage());
        when(getBusinessPartnerPort.getById(PARTNER_ID)).thenReturn(Optional.of(BusinessPartnerGenerator.generate()));
        doThrow(new IllegalStateException("docbox unavailable")).when(renderAndUploadDocumentPort).forCertificateDocument(any());

        assertThatThrownBy(() -> handlerUnderTest.process(partnerChange()))
                .isInstanceOf(IllegalStateException.class).hasMessage("docbox unavailable");

        verify(renderAndUploadDocumentPort).forCertificateDocument(any());
        verifyNoInteractions(getApplicationPort);
    }

    private static Registration registrationWithoutImage() {
        return new RegistrationGenerator().generate(r -> r.businessPartnerId(PARTNER_ID).registrationImageUrl(null));
    }

    private static RegistrationCertificateRequest partnerChange() {
        return new RegistrationCertificateRequest(REGISTRATION_ID, null, RegistrationChangeType.BUSINESS_PARTNER_CHANGE,
                CHANGE_DATE, "certificate-request-1");
    }
}
