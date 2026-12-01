package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.register;

import ch.admin.bazg.prezius.common.domain.register.RegistrationDetailType;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationStatus;
import ch.admin.bazg.prezius.register.publicapi.client.model.GetRegistrationPublicResponseDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PreziusRegisterRegistrationMapperTest {

    private final PreziusRegisterRegistrationMapper mapperUnderTest = Mappers.getMapper(PreziusRegisterRegistrationMapper.class);

    @Test
    void toRegistration_whenDtoContainsValues_thenMapAllFields() {
        final GetRegistrationPublicResponseDto dto = new GetRegistrationPublicResponseDto();
        dto.setId(UUID.fromString("01971768-bdbd-7843-8df3-bf1c4fc08870"));
        dto.setBusinessId("PMRM-021194");
        dto.setDocumentIdEn(UUID.fromString("01971768-bdbd-7843-8df3-bf1c4fc08870"));
        dto.setDocumentIdDe(UUID.fromString("01971768-bdbd-7b71-a9ea-fe0b8822c5b1"));
        dto.setDocumentIdFr(UUID.fromString("01971768-bdbd-7d43-afdd-33ce1e07b0a7"));
        dto.setDocumentIdIt(UUID.fromString("01971768-bdbd-7a3e-8f88-d241cde5f85b"));
        dto.setBusinessPartnerId("bp-id");
        dto.setDetailType(ch.admin.bazg.prezius.register.publicapi.client.model.RegistrationDetailType.RESPONSIBILITY_MARK);
        dto.setBusinessPartnerName("Business Partner");
        dto.setBusinessPartnerStreet("Street 1");
        dto.setBusinessPartnerZipCode("3000");
        dto.setBusinessPartnerCity("Bern");
        dto.setRegisteredOn(LocalDate.of(2024, 3, 8));
        dto.setExpiresOn(LocalDate.of(2030, 3, 8));
        dto.setLastRenewalOn(LocalDate.of(2025, 3, 8));
        dto.setDeletedOn(LocalDate.of(2025, 6, 1));
        dto.setModifiedAt(LocalDateTime.of(2025, 6, 1, 10, 30, 0));
        dto.setStatus(GetRegistrationPublicResponseDto.StatusEnum.ACTIVE);
        dto.setRegistrationImageUrl("https://example.com/image");
        dto.setRegistrationUrl("https://example.com/registration");

        final Registration result = mapperUnderTest.toRegistration(dto);

        assertThat(result.id()).isEqualTo(dto.getId());
        assertThat(result.businessId()).isEqualTo(dto.getBusinessId());
        assertThat(result.documentIdEn()).isEqualTo(dto.getDocumentIdEn());
        assertThat(result.documentIdDe()).isEqualTo(dto.getDocumentIdDe());
        assertThat(result.documentIdFr()).isEqualTo(dto.getDocumentIdFr());
        assertThat(result.documentIdIt()).isEqualTo(dto.getDocumentIdIt());
        assertThat(result.businessPartnerId()).isEqualTo(dto.getBusinessPartnerId());
        assertThat(result.detailType()).isEqualTo(RegistrationDetailType.fromName(dto.getDetailType().name()));
        assertThat(result.businessPartnerName()).isEqualTo(dto.getBusinessPartnerName());
        assertThat(result.businessPartnerStreet()).isEqualTo(dto.getBusinessPartnerStreet());
        assertThat(result.businessPartnerZipCode()).isEqualTo(dto.getBusinessPartnerZipCode());
        assertThat(result.businessPartnerCity()).isEqualTo(dto.getBusinessPartnerCity());
        assertThat(result.registeredOn()).isEqualTo(dto.getRegisteredOn());
        assertThat(result.expiresOn()).isEqualTo(dto.getExpiresOn());
        assertThat(result.lastRenewalOn()).isEqualTo(dto.getLastRenewalOn());
        assertThat(result.deletedOn()).isEqualTo(dto.getDeletedOn());
        assertThat(result.modifiedAt()).isEqualTo(dto.getModifiedAt().toLocalDate());
        assertThat(result.status()).isEqualTo(RegistrationStatus.ACTIVE);
        assertThat(result.registrationImageUrl()).isEqualTo(dto.getRegistrationImageUrl());
        assertThat(result.registrationUrl()).isEqualTo(dto.getRegistrationUrl());
    }

    @Test
    void toRegistration_whenOptionalFieldsAreMissing_thenKeepThemNull() {
        final GetRegistrationPublicResponseDto dto = new GetRegistrationPublicResponseDto();
        dto.setId(UUID.randomUUID());
        dto.setBusinessId("PMRM-021194");

        final Registration result = mapperUnderTest.toRegistration(dto);

        assertThat(result.businessPartnerId()).isNull();
        assertThat(result.detailType()).isNull();
        assertThat(result.expiresOn()).isNull();
        assertThat(result.lastRenewalOn()).isNull();
        assertThat(result.deletedOn()).isNull();
        assertThat(result.modifiedAt()).isNull();
        assertThat(result.status()).isNull();
        assertThat(result.registrationImageUrl()).isNull();
        assertThat(result.registrationUrl()).isNull();
    }
}
