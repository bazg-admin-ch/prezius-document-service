package ch.admin.bazg.prezius.document.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bazg.prezius.document.application.ports.out.SendNotificationPort;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!notification-mock")
@RequiredArgsConstructor
@Slf4j
class NotificationKafkaAdapter implements SendNotificationPort {

    private static final String LOG_MESSAGE = "Sent %s: {}.".formatted(NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

    private final TransactionalOutbox outbox;
    private final NotificationProperties notificationProperties;
    private final NotificationMessages notificationMessages;
    private final NotificationAttachments notificationAttachments;

    @Override
    public void sendRegistrationDocumentAvailableNotification(final Registration registration,
                                                               final String documentName,
                                                               final String documentId,
                                                               final String documentLink) {
        final var command = NotificationCreateNotificationCommandBuilder.create()
                .businessPartnerId(registration.businessPartnerId())
                .businessPartnerRole(notificationProperties.businessPartnerRole())
                .applicationId(notificationProperties.applicationId())
                .messages(notificationMessages.getRegistrationDocumentAvailableMessages(
                        registration,
                        documentName,
                        documentId,
                        documentLink
                ))
                .attachments(notificationAttachments.getRegistrationDocumentAvailableAttachments(documentLink))
                .build();
        outbox.sendMessage(command, NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC);

        log.info(LOG_MESSAGE, registration.businessId());
    }
}
