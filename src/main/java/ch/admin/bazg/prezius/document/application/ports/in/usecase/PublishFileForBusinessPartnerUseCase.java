package ch.admin.bazg.prezius.document.application.ports.in.usecase;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

@Validated
public interface PublishFileForBusinessPartnerUseCase {

    void process(@NotNull @Valid Input input);

    default void process(final String correlationId, final String fileId, final DocumentType documentType) {
        process(new Input(correlationId, fileId, null, null, documentType, null, false, null));
    }

    default void process(final String correlationId,
                         final String fileId,
                         final DocumentType documentType,
                         final boolean publishForBusinessPartner,
                         final DocumentSource documentSource) {
        process(new Input(correlationId, fileId, null, null, documentType, documentSource, publishForBusinessPartner, null));
    }

    record Input(
            @NotBlank
            String correlationId,
            @NotBlank
            String fileId,
            String documentId,
            String fileName,
            @NotNull
            DocumentType documentType,
            DocumentSource documentSource,
            boolean publishForBusinessPartner,
            String businessPartnerId
    ) {
    }
}
