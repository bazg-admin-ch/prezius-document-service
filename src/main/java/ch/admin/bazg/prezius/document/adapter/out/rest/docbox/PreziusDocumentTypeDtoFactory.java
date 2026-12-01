package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Archive;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Description;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.DocTypeRegistrationDto;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Document;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Language;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class PreziusDocumentTypeDtoFactory {

    private static final Map<Language, Locale> SUPPORTED_LANGUAGES;

    static {
        SUPPORTED_LANGUAGES = new LinkedHashMap<>();
        SUPPORTED_LANGUAGES.put(Language.DE, Locale.GERMAN);
        SUPPORTED_LANGUAGES.put(Language.FR, Locale.FRENCH);
        SUPPORTED_LANGUAGES.put(Language.IT, Locale.ITALIAN);
        SUPPORTED_LANGUAGES.put(Language.EN, Locale.ENGLISH);
    }

    private final MessageSource messageSource;

    public DocTypeRegistrationDto createDto(final PreziusDocumentTypeEnum docType) {
        final List<Description> descriptions = SUPPORTED_LANGUAGES.entrySet().stream()
                .map(entry -> Description.builder()
                        .lang(entry.getKey())
                        .name(messageSource.getMessage("document-type." + docType.name() + ".name", null, entry.getValue()))
                        .abbreviation(messageSource.getMessage("document-type." + docType.name() + ".abbreviation", null, entry.getValue()))
                        .build())
                .toList();

        final var documentBuilder = Document.builder()
                .docType(docType.getDocType())
                .templateConfigName(docType.getTemplateConfigName())
                .descriptions(descriptions);

        if (docType.getRetentionTimeMeta() != null) {
            documentBuilder.retentionTimeMeta(docType.getRetentionTimeMeta());
        }

        final var dtoBuilder = DocTypeRegistrationDto.builder()
                .document(documentBuilder.build())
                .archiveStrategy(docType.getArchiveStrategy());

        if (docType.getArchiveDocClass() != null) {
            dtoBuilder.archive(Archive.builder()
                    .docClass(docType.getArchiveDocClass())
                    .indexType(docType.getArchiveIndexType())
                    .build());
        }

        return dtoBuilder.build();
    }
}
