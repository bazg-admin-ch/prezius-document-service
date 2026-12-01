package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import org.springframework.core.io.Resource;

public interface DownloadDocumentPort {

    Resource getLastByDocumentTypeAndId(DocumentType documentType, String correlationId);
    Resource getById(String fileId);

}
