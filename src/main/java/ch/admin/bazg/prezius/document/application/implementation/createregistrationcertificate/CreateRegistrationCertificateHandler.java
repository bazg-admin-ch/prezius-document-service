package ch.admin.bazg.prezius.document.application.implementation.createregistrationcertificate;

import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationCertificateRequest;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationChangeType;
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

import java.time.LocalDate;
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
    public void process(final RegistrationCertificateRequest request) {
        final var registrationDocumentData = registrationDocumentDataProvider.getById(request.registrationId());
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

        if (!FeatureFlags.PREZIUS_3_0.isActive()) {
            return;
        }
        if (StringUtils.hasText(request.applicationId())) {
            final UUID applicationUuid = UUID.fromString(request.applicationId());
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
        } else if (request.changeType() == RegistrationChangeType.BUSINESS_PARTNER_CHANGE) {
            registrationDocumentData.businessPartner().ifPresent(bp -> createBusinessPartnerChangeCertificate(request, registrationDocumentData, bp));
        }
    }

    private void createBusinessPartnerChangeCertificate(final RegistrationCertificateRequest request,
                                                       final RegistrationDocumentDataProvider.RegistrationDocumentData data,
                                                       final BusinessPartner businessPartner) {
        final Locale locale = resolveLocale(businessPartner.correspondenceLanguage());
        final LocalDate changeDate = request.changeDate();
        final String sourceId = EkDocumentIdGenerator.generateForChange(data.registration(), locale, request.certificateRequestId(), changeDate);
        final var input = RenderAndUploadDocumentPort.CertificateDocumentInput.builder()
                .registration(data.registration())
                .businessPartner(businessPartner)
                .registrationImageAsBase64Bytes(data.registrationImageAsBase64Bytes())
                .locale(locale)
                .sourceId(sourceId)
                .changeType(RegistrationChangeType.BUSINESS_PARTNER_CHANGE)
                .changeDate(changeDate)
                .build();
        renderAndUploadDocumentPort.forCertificateDocument(input);
        log.info("Business partner change certificate is created for registration {} and certificate request {}.", data.registration().id(), request.certificateRequestId());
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
