package ch.admin.bazg.prezius.document.application.implementation.createregistrationpdfsummarydocument;

import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateRegistrationPdfSummaryDocumentUseCase;
import ch.admin.bazg.prezius.document.application.ports.out.RenderAndUploadDocumentPort;
import ch.admin.bazg.prezius.document.application.services.RegistrationDocumentDataProvider;
import ch.admin.bazg.prezius.document.config.FeatureFlags;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static ch.admin.bazg.prezius.document.application.services.RegistrationDocumentLanguages.SUPPORTED_LANGUAGES;

@Component
@RequiredArgsConstructor
@Transactional
@Slf4j
class CreateRegistrationPdfSummaryDocumentHandler implements CreateRegistrationPdfSummaryDocumentUseCase {

    private final RegistrationDocumentDataProvider registrationDocumentDataProvider;
    private final RenderAndUploadDocumentPort renderAndUploadDocumentPort;

    @Override
    public void process(final String registrationId) {
        if (!FeatureFlags.DFEA_3318_BEGLEITDOKUMENTE.isActive()) {
            return;
        }

        final var registrationDocumentData = registrationDocumentDataProvider.getById(registrationId);
        SUPPORTED_LANGUAGES.forEach(locale -> {
            final var input = RenderAndUploadDocumentPort.RegistrationDocumentInput.builder()
                                                                                   .registration(registrationDocumentData.registration())
                                                                                   .businessPartner(registrationDocumentData.registrationDocumentBusinessPartner())
                                                                                   .registrationImageAsBase64Bytes(registrationDocumentData.registrationImageAsBase64Bytes())
                                                                                   .locale(locale)
                                                                                   .build();
            renderAndUploadDocumentPort.forRegistrationDocument(input);
            log.info("Registration PDF summary in language {} is created. Registration: {}",
                     locale.getLanguage(),
                     registrationDocumentData.registration());
        });
    }
}
