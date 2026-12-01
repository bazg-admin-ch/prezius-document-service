package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RelDto {

    /**
     * Source ID of the related document.
     */
    String sourceId;

    /**
     * Doc type id of the related document (which was previously registered).
     */
    PreziusDocumentTypeEnum docTypeId;

}
