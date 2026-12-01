package ch.admin.bazg.prezius.document.adapter.out.kafka.notification;

import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import ch.admin.bit.jeap.messaging.transactionaloutbox.outbox.TransactionalOutbox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.junit.jupiter.api.extension.ExtendWith;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationKafkaAdapterTest {

    private static final Integer APPLICATION_ID = 81;
    private static final String BUSINESS_PARTNER_ROLE = "ZKH16";
    private static final ResourceBundleMessageSource MESSAGE_SOURCE = createMessageSource();

    @Mock
    private TransactionalOutbox outbox;
    @Mock
    private NotificationProperties notificationProperties;

    private NotificationKafkaAdapter adapterUnderTest;

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @BeforeEach
    void setUp() {
        final var notificationMessages = new NotificationMessages(MESSAGE_SOURCE);
        final var notificationAttachments = new NotificationAttachments(MESSAGE_SOURCE);
        adapterUnderTest = new NotificationKafkaAdapter(
                outbox,
                notificationProperties,
                notificationMessages,
                notificationAttachments
        );
    }

    @Test
    void givenRegistrationDocument_whenSendNotification_thenSendLocalizedCommand() {
        final Registration registration = new RegistrationGenerator().generate();
        final String documentName = "registration-document.pdf";
        final String documentId = "document-id";
        final String documentLink = "https://chartera-output.example/output/deeplink/documents?sourceId=registration-id&docTypeId=MBGDB";
        when(notificationProperties.applicationId()).thenReturn(APPLICATION_ID);
        when(notificationProperties.businessPartnerRole()).thenReturn(BUSINESS_PARTNER_ROLE);

        adapterUnderTest.sendRegistrationDocumentAvailableNotification(
                registration,
                documentName,
                documentId,
                documentLink
        );

        final var commandCaptor = ArgumentCaptor.forClass(NotificationCreateNotificationCommand.class);
        verify(outbox).sendMessage(commandCaptor.capture(), eq(NotificationCreateNotificationCommand.TypeRef.DEFAULT_TOPIC));

        final var payload = commandCaptor.getValue().getPayload();
        assertThat(payload.getApplicationID()).isEqualTo(APPLICATION_ID);
        assertThat(payload.getMessages()).hasSize(4);
        assertThat(payload.getMessages()).extracting("languageCode").containsExactly("DE", "FR", "IT", "EN");
        assertThat(payload.getMessages()).allSatisfy(message -> {
            assertThat(message.getBody()).contains(
                    registration.businessId(),
                    documentName,
                    documentId,
                    documentLink
            );
        });
        assertThat(payload.getMessages().getFirst().getSubject()).isEqualTo("Neues Dokument verfügbar");
        assertThat(payload.getTarget().getBusinessPartnerForeignIDs()).isEqualTo(List.of(registration.businessPartnerId()));
        assertThat(payload.getTarget().getProfileGroupForeignIDs()).isEqualTo(List.of(BUSINESS_PARTNER_ROLE));
        assertThat(payload.getAttachments()).hasSize(1);
        assertThat(payload.getAttachments().getFirst().getAttachment()).hasSize(4);
        assertThat(payload.getAttachments().getFirst().getAttachment()).allSatisfy(attachment ->
                assertThat(attachment.getLink()).isEqualTo(documentLink)
        );
    }

    private static ResourceBundleMessageSource createMessageSource() {
        final var messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("lang/messages");
        messageSource.setDefaultEncoding(StandardCharsets.UTF_8.name());
        return messageSource;
    }
}
