package ch.admin.bazg.prezius.document.generators.dto;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.Document;

import java.util.List;

import static ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS;

public class DocumentGenerator {

    public static Document generate() {
        return Document.builder()
                .docType("document")
                .templateConfigName("PREZIUS_COSTSSUMMARY")
                .descriptions(List.of(
                        DescriptionGenerator.generate(),
                        DescriptionGenerator.generate(),
                        DescriptionGenerator.generate(),
                        DescriptionGenerator.generate()
                                     ))
                .retentionTimeMeta(RETENTION_TIME_IN_MONTH_META_TEN_YEARS)
                .build();
    }
}
