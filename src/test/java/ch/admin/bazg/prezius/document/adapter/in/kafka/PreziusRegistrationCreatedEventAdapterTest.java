package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateRegistrationCertificateUseCase;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEventReferences;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationCreatedReference;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusRegistrationCreatedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private CreateRegistrationCertificateUseCase createRegistrationCertificateUseCase;

    @InjectMocks
    private PreziusRegistrationCreatedEventAdapter adapterUnderTest;

    @Test
    void process_whenConsumingPreziusRegistrationCreatedEvent_thenCallCreateRegistrationCertificateUseCase() {
        final String registrationId = "registrationId";
        final String applicationId = "applicationId";
        final PreziusRegistrationCreatedEvent event = new PreziusRegistrationCreatedEvent();
        event.setReferences(PreziusRegistrationCreatedEventReferences.newBuilder()
                                                                     .setRegistrationReference(RegistrationCreatedReference.newBuilder()
                                                                                                                           .setRegistrationId(registrationId)
                                                                                                                           .setBusinessId("businessId")
                                                                                                                           .setSubtype(RegistrationSubtype.ASSAYER_LICENCE)
                                                                                                                           .setCreatedByApplicationId(applicationId)
                                                                                                                           .build())
                                                                     .build());

        adapterUnderTest.process(event);

        verify(createRegistrationCertificateUseCase).process(registrationId, applicationId);
    }
}
