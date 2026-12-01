package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

import java.util.List;

import static ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants.TENANT_SYSTEM;

@Value
@Builder
public class Document {

    /**
     * Name of the resource in the semantic application role ({@code system_%tenant@resource_#operation}).
     */
    @NotNull
    @Pattern(regexp = "^[a-z]{4,}$")
    @Size(max = 255)
    String docType;

    /**
     * Name of the tenant in the semantic application role ({@code system_%tenant_@resource_#operation}).
     */
    String tenantSystem = TENANT_SYSTEM;

    /**
     * Optional source system name that needs to be specified if the document originates from another system than
     * the tenant system.
     */
    @Size(max = 255)
    String sourceSystem;

    /**
     * Archiving duration in months during which the document metadata is saved in Chartera.
     * Only necessary when {@link ArchiveStrategy#IMMEDIATELY} is selected.
     * Should be the same duration that is used for archiving in DALA.
     */
    Short retentionTimeMeta;

    /**
     * BBL template name.
     */
    @NotEmpty
    @Size(max = 255)
    String templateConfigName;

    /**
     * Description of the document in all 4 languages.
     */
    @NotNull
    @Size(min = 4, max = 4)
    List<@Valid Description> descriptions;

    /**
     * Optional pattern for the document name when viewing a document in the UI.
     * Default: %docTypeName% %sourceId%
     */
    @Size(max = 255)
    String displayNameFormat;

    /**
     * Optional pattern for the filename when downloading a document.
     * Default: #f.format('%s_%s_%s', #f.date(sourceCreatedAt, 'yyyyMMdd'), #f.docType('EN'), sourceId)
     */
    @Size(max = 255)
    String fileNameFormat;

}
