package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class ArchDto {

    /**
     * Optional filename, fallback is documentType-sourceId.pdf.
     */
    String filename;

    /**
     * Optional key-value pairs for search within Dala, bound to the document class.
     */
    List<IndexDto> index;

}
