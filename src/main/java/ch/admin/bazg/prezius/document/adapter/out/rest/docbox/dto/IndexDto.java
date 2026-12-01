package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class IndexDto {

    String key;

    String value;

}
