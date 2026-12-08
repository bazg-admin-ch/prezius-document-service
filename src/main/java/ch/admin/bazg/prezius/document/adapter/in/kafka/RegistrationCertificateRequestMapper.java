package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationCertificateRequest;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Mapper(componentModel = "spring")
interface RegistrationCertificateRequestMapper {
    @Mapping(target = "registrationId", source = "references.registrationReference.registrationId")
    @Mapping(target = "applicationId", source = "references.registrationReference.updatedByApplicationId")
    @Mapping(target = "changeType", source = "references.registrationReference.changeType")
    @Mapping(target = "changeDate", source = "identity.created")
    @Mapping(target = "certificateRequestId", source = "identity.eventId")
    RegistrationCertificateRequest toRequest(PreziusRegistrationUpdatedEvent event);

    default LocalDate toChangeDate(final Instant createdAt) {
        return createdAt == null ? null : createdAt.atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
