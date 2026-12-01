package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Archive {

    /**
     * DALA document class.
     */
    @NotEmpty
    String docClass;

    /**
     * DALA index data type.
     */
    @NotNull
    ArchiveIndexType indexType;

}
