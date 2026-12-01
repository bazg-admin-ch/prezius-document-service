package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusFileUploadedEvent;
import ch.admin.bazg.prezius.PreziusOrderMaterialSentEvent;
import ch.admin.bazg.prezius.PreziusBillingCreatedEvent;
import ch.admin.bazg.prezius.PreziusPositionAnalysisDoneEvent;
import ch.admin.bazg.prezius.common.kafka.consumer.PreziusMessageConsumer;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("!test")
class KafkaEventConsumer {
    private final PreziusOrderMaterialSentEventAdapter preziusOrderMaterialSentEventAdapter;
    private final PreziusBillingCreatedEventAdapter preziusBillingCreatedEventAdapter;
    private final PreziusBatchCreatedEventAdapter preziusBatchCreatedEventAdapter;
    private final PreziusFileUploadedEventAdapter preziusFileUploadedEventAdapter;
    private final PreziusRegistrationCreatedEventAdapter preziusRegistrationCreatedEventAdapter;
    private final PreziusRegistrationUpdatedEventAdapter preziusRegistrationUpdatedEventAdapter;
    private final PreziusRegistrationDocumentOutdatedEventAdapter preziusRegistrationDocumentOutdatedEventAdapter;
    private final PreziusPositionAnalysisDoneEventAdapter preziusPositionAnalysisDoneEventAdapter;
    private final PreziusMessageConsumer messageConsumer;

    @KafkaListener(topics = {KafkaTopicConstants.PREZIUS_ORDER_MATERIAL_SENT_TOPIC_NAME})
    public void consume(final PreziusOrderMaterialSentEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusOrderMaterialSentEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusBillingCreatedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusBillingCreatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusBillingCreatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {KafkaTopicConstants.PREZIUS_BATCH_CREATED_TOPIC_NAME})
    public void consume(final PreziusBatchCreatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusBatchCreatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {KafkaTopicConstants.PREZIUS_FILE_UPLOADED_EVENT})
    public void consume(final PreziusFileUploadedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusFileUploadedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {KafkaTopicConstants.PREZIUS_REGISTRATION_CREATED_EVENT})
    public void consume(final PreziusRegistrationCreatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusRegistrationCreatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {KafkaTopicConstants.PREZIUS_REGISTRATION_UPDATED_EVENT})
    public void consume(final PreziusRegistrationUpdatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusRegistrationUpdatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusRegistrationDocumentOutdatedEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusRegistrationDocumentOutdatedEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusRegistrationDocumentOutdatedEventAdapter.process(event), event, ack);
    }

    @KafkaListener(topics = {PreziusPositionAnalysisDoneEvent.TypeRef.DEFAULT_TOPIC})
    public void consume(final PreziusPositionAnalysisDoneEvent event, final Acknowledgment ack) {
        messageConsumer.consumeWithErrorHandling(e -> preziusPositionAnalysisDoneEventAdapter.process(event), event, ack);
    }
}
