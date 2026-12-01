package ch.admin.bazg.prezius.document.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Attachment;
import ch.admin.bazg.notification.infrastructure.kafka.event.Attachments;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
class NotificationAttachments {

    private final MessageSource messageSource;

    List<Attachments> getRegistrationDocumentAvailableAttachments(final String documentLink) {
        final List<Attachment> attachments = NotificationMessages.SUPPORTED_LANGUAGES.entrySet().stream()
                .map(language -> buildAttachment(language, documentLink))
                .toList();
        return List.of(Attachments.newBuilder()
                                .setAttachment(attachments)
                                .build());
    }

    private Attachment buildAttachment(final Map.Entry<String, Locale> language, final String documentLink) {
        return Attachment.newBuilder()
                         .setLanguageCode(language.getKey())
                         .setTitle(messageSource.getMessage(
                                 "notification.registration-document-available.attachment.filename",
                                 null,
                                 language.getValue()
                         ))
                         .setLink(documentLink)
                         .build();
    }
}
