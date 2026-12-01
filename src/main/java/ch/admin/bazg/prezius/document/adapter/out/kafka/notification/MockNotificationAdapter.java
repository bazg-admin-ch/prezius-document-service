package ch.admin.bazg.prezius.document.adapter.out.kafka.notification;

import ch.admin.bazg.prezius.document.application.ports.out.SendNotificationPort;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("notification-mock")
@Slf4j
class MockNotificationAdapter implements SendNotificationPort {

    @Override
    public void sendRegistrationDocumentAvailableNotification(final Registration registration,
                                                               final String documentName,
                                                               final String documentId,
                                                               final String documentLink) {
        log.info("Mock registration document notification for registration {} and document {}.",
                 registration.businessId(), documentId);
    }
}
