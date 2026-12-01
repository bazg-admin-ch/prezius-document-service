package ch.admin.bazg.prezius.document.generators.dto;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Description;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Language;

public class DescriptionGenerator {

    public static Description generate() {
        return Description.builder()
                          .lang(Language.DE)
                          .name("Name")
                          .abbreviation("Abbreviation")
                          .build();
    }
}
