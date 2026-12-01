package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeDtoFactory;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.DocTypeRegistrationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocBoxDocumentTypeRegistrationService {

    @Qualifier("docboxAdapterServiceRestClient")
    private final RestClient restClient;
    private final PreziusDocumentTypeDtoFactory documentTypeDtoFactory;

    private static final String DOCUMENT_TYPES_ENDPOINT_PATH = "/docbox-storage-service/api/storage/doc-types/v2/{doc-type-id}";

    /**
     * Registers all known DocumentTypes with the docbox storage service.
     * <p>
     * DocumentTypes that are already known in docbox will not be updated. A DocumentType is considered known by
     * docbox if there is a DocType with the same identifier registered in the docbox storage service.
     * <p>
     * Any and all errors encountered when registering a DocumentType are logged but not rethrown. This is necessary
     * so the document service may startup even if the docbox storage service should not be available.
     */
    public void registerDocTypes() {
        log.info("Starting DocumentTypes registration");
        for (final PreziusDocumentTypeEnum preziusDocumentType : PreziusDocumentTypeEnum.values()) {
            registerDocType(preziusDocumentType.name(), documentTypeDtoFactory.createDto(preziusDocumentType));
        }
        log.info("End of DocumentType registration");
    }

    @Retryable
    void registerDocType(final String docTypeId, final DocTypeRegistrationDto docTypeRegistrationDto) {
        try {
            restClient
                .put()
                .uri(uriBuilder -> uriBuilder.path(DOCUMENT_TYPES_ENDPOINT_PATH).build(docTypeId))
                .body(docTypeRegistrationDto)
                .retrieve()
                .body(Void.class);
            log.info("DocumentType found or registered in docbox storage systems: {}", docTypeId);
        } catch (final Exception e) {
            log.error("Doctype not found/or could not create in docbox storage system: " + docTypeId, e);
        }
    }
}
