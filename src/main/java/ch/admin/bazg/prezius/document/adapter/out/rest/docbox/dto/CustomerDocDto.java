package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.dto;

import lombok.Builder;

import java.time.ZonedDateTime;
import java.util.Set;

/**
 * @param accessCode          Optional code to access the document without a login.
 * @param archive             Optional archiving data.
 * @param authorizationKeys   At least one authorization key needs to be specified. If no grouping by dossier is desired, a dummy value may be
 *                            provided. For Prezius, the business partner id would be a suitable key.
 * @param correlationId       Correlation ID for creating relations to other documents.
 * @param distributionChannel Valid values: ONLINE, MAIL, EMAIL.
 * @param language            Optional language, valid values: DE, EN, FR, IT (upper case!).
 *                            Fallback value: DE.
 * @param customerDocument    Base64 encoded document
 * @param sourceCreatedAt     Timestamp when the document has been created.
 */
@Builder
public record CustomerDocDto(String accessCode,
                             ArchDto archive,
                             Set<String> authorizationKeys,
                             String correlationId,
                             DistributionChannel distributionChannel,
                             String language,
                             String customerDocument,
                             ZonedDateTime sourceCreatedAt) {
}
