package ch.admin.bazg.prezius.document.adapter.out.kafka;

import ch.admin.bazg.notification.infrastructure.kafka.event.NotificationCreateNotificationCommand;
import ch.admin.bit.jeap.messaging.annotations.JeapMessageProducerContracts;
import org.springframework.context.annotation.Configuration;

@Configuration
@JeapMessageProducerContracts(NotificationCreateNotificationCommand.TypeRef.class)
class KafkaProducerContractConfig {
}
