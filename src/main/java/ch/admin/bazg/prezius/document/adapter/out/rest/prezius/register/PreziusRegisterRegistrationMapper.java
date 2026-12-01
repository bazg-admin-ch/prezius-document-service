package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.register;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationStatus;
import ch.admin.bazg.prezius.register.publicapi.client.model.GetRegistrationPublicResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Mapper(componentModel = "spring")
interface PreziusRegisterRegistrationMapper {

    @Mapping(source = "detailType", target = "detailType", qualifiedByName = "toRegistrationDetailType")
    @Mapping(source = "status", target = "status", qualifiedByName = "toRegistrationStatus")
    @Mapping(source = "modifiedAt", target = "modifiedAt", qualifiedByName = "toLocalDate")
    Registration toRegistration(GetRegistrationPublicResponseDto dto);

    @Named("toRegistrationDetailType")
    default RegistrationDetailType toRegistrationDetailType(
            final ch.admin.bazg.prezius.register.publicapi.client.model.RegistrationDetailType detailType
    ) {
        return detailType != null ? RegistrationDetailType.fromName(detailType.name()) : null;
    }

    @Named("toRegistrationStatus")
    default RegistrationStatus toRegistrationStatus(final GetRegistrationPublicResponseDto.StatusEnum status) {
        return status != null ? RegistrationStatus.valueOf(status.name()) : null;
    }

    @Named("toLocalDate")
    default LocalDate toLocalDate(final LocalDateTime dateTime) {
        return dateTime != null ? dateTime.toLocalDate() : null;
    }
}
