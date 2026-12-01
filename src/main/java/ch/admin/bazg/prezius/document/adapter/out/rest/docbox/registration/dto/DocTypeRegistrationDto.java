package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;


@Value
@Builder
public class DocTypeRegistrationDto {

    @NotNull
    @Valid
    Document document;

    @NotNull
    ArchiveStrategy archiveStrategy;

    /**
     * Archiving configuration, only necessary when {@link ArchiveStrategy#IMMEDIATELY} is selected.
     */
    @Valid
    Archive archive;

    @AssertTrue(message = "archive must be not null if archive strategy is IMMEDIATELY")
    private boolean isArchiveSet() {
        return !(ArchiveStrategy.IMMEDIATELY.equals(archiveStrategy) && archive == null);
    }

}
