package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration;

import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile({"ref", "abn", "prod"})
@RequiredArgsConstructor
@Component
class ApplicationStartupEventService implements ApplicationListener<ApplicationReadyEvent> {

    private final DocBoxDocumentTypeRegistrationService docBoxDocumentTypeRegistrationService;

    @Override
    public void onApplicationEvent(@NotNull final ApplicationReadyEvent event) {
        docBoxDocumentTypeRegistrationService.registerDocTypes();
    }
}
