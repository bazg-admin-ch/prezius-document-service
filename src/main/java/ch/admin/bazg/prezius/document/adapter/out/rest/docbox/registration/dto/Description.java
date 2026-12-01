package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;



@Value
@Builder
public class Description {

    @NotNull
    Language lang;

    /**
     * Name of the document in the given language.
     */
    @NotEmpty
    @Size(max = 255)
    String name;

    /**
     * Abbreviation for the document in the given language.
     */
    @NotEmpty
    @Size(max = 255)
    String abbreviation;

}
