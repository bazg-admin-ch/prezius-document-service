package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;

@SuppressWarnings("java:S6218") /* warning says that equals method might not work with byte[], but we do not need it for Port Inputs */
public interface UploadDocumentPort {

    void upload(Input input);

    record Input(
            DocumentType documentType,
            ControlOffice office,
            String businessPartnerId,
            String intermediaryBusinessPartnerId,
            String sourceId,
            String groupCorrelationId,
            byte[] fileContent,
            String language
    ) {
    }
}
