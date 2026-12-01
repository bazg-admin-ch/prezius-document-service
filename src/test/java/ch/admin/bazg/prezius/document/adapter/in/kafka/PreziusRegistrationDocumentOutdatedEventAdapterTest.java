package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateRegistrationPdfSummaryDocumentUseCase;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEvent;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEventReferences;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.RegistrationDocumentOutdatedReference;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.RegistrationSubtype;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusRegistrationDocumentOutdatedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private CreateRegistrationPdfSummaryDocumentUseCase createRegistrationPdfSummaryDocumentUseCase;

    @InjectMocks
    private PreziusRegistrationDocumentOutdatedEventAdapter adapterUnderTest;

    @Test
    void process_whenConsumingPreziusRegistrationDocumentOutdatedEvent_thenCallCreateRegistrationPdfSummaryDocumentUseCase() {
        final String registrationId = "registrationId";
        final PreziusRegistrationDocumentOutdatedEvent event = new PreziusRegistrationDocumentOutdatedEvent();
        event.setReferences(PreziusRegistrationDocumentOutdatedEventReferences.newBuilder()
                                                                                .setRegistrationReference(RegistrationDocumentOutdatedReference.newBuilder()
                                                                                                                                                 .setRegistrationId(registrationId)
                                                                                                                                                 .setBusinessId("businessId")
                                                                                                                                                 .setSubtype(RegistrationSubtype.ASSAYER_LICENCE)
                                                                                                                                                 .build())
                                                                                .build());

        adapterUnderTest.process(event);

        verify(createRegistrationPdfSummaryDocumentUseCase).process(registrationId);
    }
}
