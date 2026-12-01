package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.input;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.document.application.ports.out.DownloadDocumentPort;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Profile("!mock-restclient")
@RequiredArgsConstructor
class PreziusInputRestApiAdapter implements DownloadDocumentPort {

    @Qualifier("preziusInputRestClient")
    final RestClient restClient;

    @Override
    @Retryable
    public Resource getLastByDocumentTypeAndId(final DocumentType documentType, final String correlationId) {
        return restClient
                .get()
                .uri("/public-api/documents/{correlationId}/{documentType}/files/last", correlationId, documentType.name())
                .retrieve()
                .body(Resource.class);
    }

    @Override
    @Retryable
    public Resource getById(final String fileId) {
        return restClient
                .get()
                .uri("/public-api/files/{fileId}", fileId)
                .retrieve()
                .body(Resource.class);
    }
}
