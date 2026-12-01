package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto;

import lombok.Builder;
import lombok.Value;

import java.time.ZonedDateTime;
import java.util.Set;

@Value
@Builder
public class DocDto {

    /**
     * Optional code to access the document without a login.
     */
    String accessCode;

    /**
     * At least one authorization key needs to be specified. If no grouping by dossier is desired, a dummy value may be
     * provided. For Prezius, the business partner id would be a suitable key.
     */
    Set<String> authorizationKeys;

    /**
     * Correlation ID for creating relations to other documents.
     */
    String correlationId;

    /**
     * Valid values: ONLINE, MAIL, EMAIL.
     */
    DistributionChannel distributionChannel;

    /**
     * Optional language, valid values: DE, EN, FR, IT (upper case!).
     * Fallback value: DE.
     */
    String language;

    /**
     * Base64 encoded XML which will be processed by Docucom.
     */
    String rawDocument;

    /**
     * Timestamp when the document has been created.
     */
    ZonedDateTime sourceCreatedAt;

}
