package ch.admin.bazg.prezius.document.application.implementation.createregistrationcertificate;

import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateRegistrationCertificateUseCase;
import ch.admin.bazg.prezius.document.application.services.RegistrationDocumentDataProvider;
import ch.admin.bazg.prezius.document.application.ports.out.GetApplicationPort;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.config.FeatureFlags;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.UUID;

import static ch.admin.bazg.prezius.document.application.services.RegistrationDocumentLanguages.SUPPORTED_LANGUAGES;

@Component
@RequiredArgsConstructor
@Transactional
@Slf4j
class CreateRegistrationCertificateHandler implements CreateRegistrationCertificateUseCase {

    private final RegistrationDocumentDataProvider registrationDocumentDataProvider;
    private final GetApplicationPort getApplicationPort;
    private final RenderAndUploadDocumentPort renderAndUploadDocumentPort;

    @Override
    public void process(final String registrationId, final String applicationId) {
        final var registrationDocumentData = registrationDocumentDataProvider.getById(registrationId);
        if (!FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive()) {
            SUPPORTED_LANGUAGES.forEach(locale -> {
                final var input = RenderAndUploadDocumentPort.RegistrationDocumentInput.builder()
                                                                                       .registration(registrationDocumentData.registration())
                                                                                       .businessPartner(registrationDocumentData.registrationDocumentBusinessPartner())
                                                                                       .registrationImageAsBase64Bytes(registrationDocumentData.registrationImageAsBase64Bytes())
                                                                                       .locale(locale)
                                                                                       .build();
                renderAndUploadDocumentPort.forRegistrationDocument(input);
                log.info("Registration in language {} is created. Registration: {}",
                         locale.getLanguage(),
                         registrationDocumentData.registration());
            });
        }

        if (FeatureFlags.PREZIUS_3_0.isActive() && StringUtils.hasText(applicationId)) {
            final UUID applicationUuid = UUID.fromString(applicationId);
            registrationDocumentData.businessPartner().ifPresent(bp -> {
                final ApplicationType applicationType = getApplicationPort.getApplicationType(applicationUuid);
                final Locale bpLocale = resolveLocale(bp.correspondenceLanguage());
                final String sourceId = EkDocumentIdGenerator.generate(registrationDocumentData.registration(), bpLocale, applicationUuid);
                renderAndUploadDocumentPort.forCertificateDocument(RenderAndUploadDocumentPort.CertificateDocumentInput.builder()
                                                                                                                     .registration(registrationDocumentData.registration())
                                                                                                                     .businessPartner(bp)
                                                                                                                     .registrationImageAsBase64Bytes(registrationDocumentData.registrationImageAsBase64Bytes())
                                                                                                                     .locale(bpLocale)
                                                                                                                     .sourceId(sourceId)
                                                                                                                     .applicationType(applicationType)
                                                                                                                     .build());
                log.info("Certificate document is created for registration {}.", registrationDocumentData.registration().id());
            });
        }
    }

    static Locale resolveLocale(final String correspondenceLanguage) {
        if (correspondenceLanguage == null) {
            return Locale.GERMAN;
        }
        return switch (correspondenceLanguage.toLowerCase(Locale.ROOT)) {
            case "de" -> Locale.GERMAN;
            case "en" -> Locale.ENGLISH;
            case "fr" -> Locale.FRENCH;
            case "it" -> Locale.ITALIAN;
            default -> Locale.GERMAN;
        };
    }
}
