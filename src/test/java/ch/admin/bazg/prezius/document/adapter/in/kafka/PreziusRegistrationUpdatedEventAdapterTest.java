package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateRegistrationCertificateUseCase;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationCertificateRequest;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationChangeType;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEventReferences;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationUpdatedReference;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventIdentity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mapstruct.factory.Mappers;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusRegistrationUpdatedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @Mock
    private CreateRegistrationCertificateUseCase createRegistrationCertificateUseCase;

    @Spy
    private RegistrationCertificateRequestMapper mapper = Mappers.getMapper(RegistrationCertificateRequestMapper.class);

    @InjectMocks
    private PreziusRegistrationUpdatedEventAdapter adapterUnderTest;

    @Test
    void process_whenConsumingPreziusRegistrationUpdatedEvent_thenCallCreateRegistrationCertificateUseCase() {
        final String registrationId = "registrationId";
        final String applicationId = "applicationId";
        final PreziusRegistrationUpdatedEvent event = new PreziusRegistrationUpdatedEvent();
        final Instant createdAt = Instant.parse("2025-09-04T12:00:00Z");
        event.setIdentity(new AvroDomainEventIdentity("event-id", "idempotence-id", createdAt));
        event.setReferences(PreziusRegistrationUpdatedEventReferences.newBuilder()
                                                                     .setRegistrationReference(RegistrationUpdatedReference.newBuilder()
                                                                                                                           .setRegistrationId(registrationId)
                                                                                                                           .setBusinessId("businessId")
                                                                                                                           .setSubtype(RegistrationSubtype.ASSAYER_LICENCE)
                                                                                                                           .setUpdatedByApplicationId(applicationId)
                                                                                                                           .build())
                                                                     .build());

        adapterUnderTest.process(event);

        verify(createRegistrationCertificateUseCase).process(new RegistrationCertificateRequest(registrationId, applicationId, null, LocalDate.of(2025, 9, 4), "event-id"));
    }

    @Test
    void process_whenPartnerChangedWithoutApplication_thenForwardChangeAndCertificateRequest() {
        final Instant createdAt = Instant.parse("2025-09-04T12:00:00Z");
        final var registration = RegistrationUpdatedReference.newBuilder()
                .setRegistrationId("registration-id")
                .setBusinessId("PMRM-021194")
                .setSubtype(RegistrationSubtype.RESPONSIBILITY_MARK)
                .setChangeType(ch.admin.bazg.prezius.event.registration.v1.RegistrationChangeType.BUSINESS_PARTNER_CHANGE)
                .build();
        final var event = new PreziusRegistrationUpdatedEvent();
        event.setIdentity(new AvroDomainEventIdentity("event-id", "idempotence-id", createdAt));
        event.setReferences(PreziusRegistrationUpdatedEventReferences.newBuilder()
                .setRegistrationReference(registration).build());

        adapterUnderTest.process(event);

        verify(createRegistrationCertificateUseCase).process(new RegistrationCertificateRequest(
                "registration-id", null, RegistrationChangeType.BUSINESS_PARTNER_CHANGE, LocalDate.of(2025, 9, 4), "event-id"));
    }
}
