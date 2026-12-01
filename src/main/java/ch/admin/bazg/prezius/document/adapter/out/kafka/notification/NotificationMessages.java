package ch.admin.bazg.prezius.document.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.Message;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
class NotificationMessages {

    static final Map<String, Locale> SUPPORTED_LANGUAGES;

    static {
        final var supportedLanguages = new LinkedHashMap<String, Locale>();
        supportedLanguages.put("DE", Locale.GERMAN);
        supportedLanguages.put("FR", Locale.FRENCH);
        supportedLanguages.put("IT", Locale.ITALIAN);
        supportedLanguages.put("EN", Locale.ENGLISH);
        SUPPORTED_LANGUAGES = Collections.unmodifiableMap(supportedLanguages);
    }

    private final MessageSource messageSource;

    List<Message> getRegistrationDocumentAvailableMessages(final Registration registration,
                                                            final String documentName,
                                                            final String documentId,
                                                            final String documentLink) {
        return SUPPORTED_LANGUAGES.entrySet().stream()
                .map(language -> createMessage(
                        language,
                        "notification.registration-document-available.subject",
                        "notification.registration-document-available.body",
                        new Object[]{
                                getRegistrationTypeLabel(registration, language.getValue()),
                                registration.businessId(),
                                documentName,
                                documentId,
                                documentLink
                        }
                ))
                .toList();
    }

    private String getRegistrationTypeLabel(final Registration registration, final Locale locale) {
        if (registration.detailType() == null) {
            throw new IllegalStateException("Registration detail type is missing");
        }
        return messageSource.getMessage(
                "registration.registrationType." + registration.detailType().getName(),
                null,
                locale
        );
    }

    private Message createMessage(final Map.Entry<String, Locale> language,
                                  final String subjectKey,
                                  final String bodyKey,
                                  final Object[] bodyArguments) {
        return Message.newBuilder()
                      .setLanguageCode(language.getKey())
                      .setSubject(messageSource.getMessage(subjectKey, null, language.getValue()))
                      .setBody(messageSource.getMessage(bodyKey, bodyArguments, language.getValue()))
                      .build();
    }
}
