package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationCertificateRequest;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationChangeType;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEventReferences;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationSubtype;
import ch.admin.bazg.prezius.event.registration.v1.RegistrationUpdatedReference;
import ch.admin.bit.jeap.domainevent.avro.AvroDomainEventIdentity;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mapstruct.factory.Mappers;

import java.time.Instant;
import java.time.LocalDate;
import java.util.TimeZone;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationCertificateRequestMapperTest {
    private final RegistrationCertificateRequestMapper mapperUnderTest = Mappers.getMapper(RegistrationCertificateRequestMapper.class);

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    @ParameterizedTest
    @CsvSource(value = {"RENEWAL,RENEWAL", "DELETION,DELETION", "BUSINESS_PARTNER_CHANGE,BUSINESS_PARTNER_CHANGE", "NULL,NULL"}, nullValues = "NULL")
    void toRequest_whenUpdatedEventReceived_thenMapReferencesReasonAndCertificateRequest(
            final ch.admin.bazg.prezius.event.registration.v1.RegistrationChangeType avroReason,
            final RegistrationChangeType expectedReason) {
        final Instant createdAt = Instant.parse("2025-09-04T12:00:00Z");
        final var registration = RegistrationUpdatedReference.newBuilder()
                .setRegistrationId("registration-id")
                .setBusinessId("PMRM-021194")
                .setSubtype(RegistrationSubtype.RESPONSIBILITY_MARK)
                .setUpdatedByApplicationId("application-id")
                .setChangeType(avroReason)
                .build();
        final var event = new PreziusRegistrationUpdatedEvent();
        event.setIdentity(new AvroDomainEventIdentity("event-id", "idempotence-id", createdAt));
        event.setReferences(PreziusRegistrationUpdatedEventReferences.newBuilder()
                .setRegistrationReference(registration).build());

        final var request = mapperUnderTest.toRequest(event);

        assertThat(request).isEqualTo(new RegistrationCertificateRequest(
                "registration-id", "application-id", expectedReason, LocalDate.of(2025, 9, 4), "event-id"));
    }

    @ParameterizedTest
    @CsvSource({"Europe/Zurich,2025-09-05", "UTC,2025-09-04", "America/New_York,2025-09-04"})
    void toRequest_whenEventIsNearMidnight_thenUseSystemTimezoneForChangeDate(final String timezone, final LocalDate expectedDate) {
        final var event = new PreziusRegistrationUpdatedEvent();
        event.setIdentity(new AvroDomainEventIdentity("event-id", "idempotence-id", Instant.parse("2025-09-04T23:30:00Z")));
        final TimeZone originalTimezone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone(timezone));

            final var request = mapperUnderTest.toRequest(event);

            assertThat(request.changeDate()).isEqualTo(expectedDate);
            assertThat(request.certificateRequestId()).isEqualTo("event-id");
        } finally {
            TimeZone.setDefault(originalTimezone);
        }
    }

    @Test
    void toRequest_whenEventAbsent_thenReturnNull() {
        assertThat(mapperUnderTest.toRequest(null)).isNull();
    }
}
