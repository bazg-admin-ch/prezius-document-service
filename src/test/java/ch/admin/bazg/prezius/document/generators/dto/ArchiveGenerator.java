package ch.admin.bazg.prezius.document.generators.dto;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Archive;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.ArchiveIndexType;

public class ArchiveGenerator {

    public static Archive generate() {
        return Archive.builder()
                      .docClass("PREZIUS_APKZK")
                      .indexType(ArchiveIndexType.STANDARD)
                      .build();
    }
}
