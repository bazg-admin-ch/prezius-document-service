package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateRegistrationCertificateUseCase;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEventReferences;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationUpdatedReference;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusRegistrationUpdatedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private CreateRegistrationCertificateUseCase createRegistrationCertificateUseCase;

    @InjectMocks
    private PreziusRegistrationUpdatedEventAdapter adapterUnderTest;

    @Test
    void process_whenConsumingPreziusRegistrationUpdatedEvent_thenCallCreateRegistrationCertificateUseCase() {
        final String registrationId = "registrationId";
        final String applicationId = "applicationId";
        final PreziusRegistrationUpdatedEvent event = new PreziusRegistrationUpdatedEvent();
        event.setReferences(PreziusRegistrationUpdatedEventReferences.newBuilder()
                                                                     .setRegistrationReference(RegistrationUpdatedReference.newBuilder()
                                                                                                                           .setRegistrationId(registrationId)
                                                                                                                           .setBusinessId("businessId")
                                                                                                                           .setSubtype(RegistrationSubtype.ASSAYER_LICENCE)
                                                                                                                           .setUpdatedByApplicationId(applicationId)
                                                                                                                           .build())
                                                                     .build());

        adapterUnderTest.process(event);

        verify(createRegistrationCertificateUseCase).process(registrationId, applicationId);
    }
}
