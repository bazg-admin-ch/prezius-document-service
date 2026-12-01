package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusBillingCreatedEvent;
import ch.admin.bazg.prezius.PreziusFileUploadedEvent;
import ch.admin.bazg.prezius.PreziusOrderMaterialSentEvent;
import ch.admin.bazg.prezius.common.kafka.consumer.PreziusMessageConsumer;
import ch.admin.bazg.prezius.document.generators.event.PreziusBatchCreatedEventGenerator;
import ch.admin.bazg.prezius.document.generators.event.PreziusBillingCreatedEventGenerator;
import ch.admin.bazg.prezius.document.generators.event.PreziusFileUploadedEventGenerator;
import ch.admin.bazg.prezius.document.generators.event.PreziusOrderMaterialSentEventGenerator;
import ch.admin.bazg.prezius.document.generators.event.PreziusPositionAnalysisDoneEventGenerator;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEvent;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEventReferences;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.RegistrationDocumentOutdatedReference;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEventReferences;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEventReferences;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationCreatedReference;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationUpdatedReference;
import ch.admin.bit.jeap.messaging.avro.AvroMessage;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.Acknowledgment;

import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@SuppressWarnings("unchecked")
@ExtendWith(MockitoExtension.class)
class KafkaEventConsumerTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private PreziusOrderMaterialSentEventAdapter preziusOrderMaterialSentEventAdapter;
    @Mock
    private PreziusBillingCreatedEventAdapter preziusBillingCreatedEventAdapter;
    @Mock
    private PreziusBatchCreatedEventAdapter preziusBatchCreatedEventAdapter;
    @Mock
    private PreziusFileUploadedEventAdapter preziusFileUploadedEventAdapter;
    @Mock
    private PreziusRegistrationCreatedEventAdapter preziusRegistrationCreatedEventAdapter;
    @Mock
    private PreziusRegistrationUpdatedEventAdapter preziusRegistrationUpdatedEventAdapter;
    @Mock
    private PreziusRegistrationDocumentOutdatedEventAdapter preziusRegistrationDocumentOutdatedEventAdapter;
    @Mock
    private PreziusPositionAnalysisDoneEventAdapter preziusPositionAnalysisDoneEventAdapter;
    @Mock
    private PreziusMessageConsumer preziusMessageConsumer;

    @InjectMocks
    KafkaEventConsumer consumerUnderTest;

    @Test
    void whenConsumeOrderMaterialSentEvent_thenProcessAndSendAcknowledge() {
        final PreziusOrderMaterialSentEventGenerator generator = new PreziusOrderMaterialSentEventGenerator();
        final PreziusOrderMaterialSentEvent event = generator.generate();
        final Acknowledgment ack = mock();

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(preziusOrderMaterialSentEventAdapter).process(event);
    }

    @Test
    void whenConsumeBillingCreatedEvent_thenProcessAndSendAcknowledge() {
        final PreziusBillingCreatedEventGenerator generator = new PreziusBillingCreatedEventGenerator();
        final PreziusBillingCreatedEvent event = generator.generate();
        final Acknowledgment ack = mock();

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(preziusBillingCreatedEventAdapter).process(event);
    }

    @Test
    void whenConsumeBatchCreatedEvent_thenProcessAndSendAcknowledge() {
        final PreziusBatchCreatedEventGenerator generator = new PreziusBatchCreatedEventGenerator();
        final PreziusBatchCreatedEvent event = generator.generate();
        final Acknowledgment ack = mock();

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(preziusBatchCreatedEventAdapter).process(event);
    }

    @Test
    void whenConsumerFileUploadedEvent_thenProcessAndSendAcknowledge() {
        final PreziusFileUploadedEventGenerator generator = new PreziusFileUploadedEventGenerator();
        final PreziusFileUploadedEvent event = generator.generate();
        final Acknowledgment ack = mock();

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(preziusFileUploadedEventAdapter).process(event);
    }

    @Test
    void whenConsumePreziusRegistrationCreatedEvent_thenProcessAndSendAcknowledge() {
        final String registrationId = "registrationId";
        final PreziusRegistrationCreatedEvent event = new PreziusRegistrationCreatedEvent();
        event.setReferences(PreziusRegistrationCreatedEventReferences.newBuilder()
                                                                     .setRegistrationReference(RegistrationCreatedReference.newBuilder()
                                                                                                                           .setRegistrationId(registrationId)
                                                                                                                           .setBusinessId("businessId")
                                                                                                                           .setSubtype(RegistrationSubtype.ASSAYER_LICENCE)
                                                                                                                           .build())
                                                                     .build());
        final Acknowledgment ack = mock();

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(preziusRegistrationCreatedEventAdapter).process(event);
    }

    @Test
    void whenConsumePreziusRegistrationUpdatedEvent_thenProcessAndSendAcknowledge() {
        final String registrationId = "registrationId";
        final PreziusRegistrationUpdatedEvent event = new PreziusRegistrationUpdatedEvent();
        event.setReferences(PreziusRegistrationUpdatedEventReferences.newBuilder()
                                                                     .setRegistrationReference(RegistrationUpdatedReference.newBuilder()
                                                                                                                           .setRegistrationId(registrationId)
                                                                                                                           .setBusinessId("businessId")
                                                                                                                           .setSubtype(RegistrationSubtype.ASSAYER_LICENCE)
                                                                                                                           .build())
                                                                     .build());
        final Acknowledgment ack = mock();

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(preziusRegistrationUpdatedEventAdapter).process(event);
    }

    @Test
    void whenConsumePreziusRegistrationDocumentOutdatedEvent_thenProcessAndSendAcknowledge() {
        final String registrationId = "registrationId";
        final PreziusRegistrationDocumentOutdatedEvent event = new PreziusRegistrationDocumentOutdatedEvent();
        event.setReferences(PreziusRegistrationDocumentOutdatedEventReferences.newBuilder()
                                                                                .setRegistrationReference(RegistrationDocumentOutdatedReference.newBuilder()
                                                                                                                                                 .setRegistrationId(registrationId)
                                                                                                                                                 .setBusinessId("businessId")
                                                                                                                                                 .setSubtype(ch.admin.bazg.prezius.event.registration.documentoutdated.v1.RegistrationSubtype.ASSAYER_LICENCE)
                                                                                                                                                 .build())
                                                                                .build());
        final Acknowledgment ack = mock();

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(preziusRegistrationDocumentOutdatedEventAdapter).process(event);
    }

    @Test
    void whenConsumePreziusPositionAnalysisDoneEvent_thenProcessAndSendAcknowledge() {
        final var event = new PreziusPositionAnalysisDoneEventGenerator().generate();
        final Acknowledgment ack = mock();

        consumerUnderTest.consume(event, ack);

        final ArgumentCaptor<Consumer<AvroMessage>> argumentCaptor = ArgumentCaptor.forClass(Consumer.class);
        verify(preziusMessageConsumer).consumeWithErrorHandling(argumentCaptor.capture(), any(), any());
        argumentCaptor.getValue().accept(event);
        verify(preziusPositionAnalysisDoneEventAdapter).process(event);
    }
}
