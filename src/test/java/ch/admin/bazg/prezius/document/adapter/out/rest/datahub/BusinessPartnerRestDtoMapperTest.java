package ch.admin.bazg.prezius.document.adapter.out.rest.datahub;

import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {BusinessPartnerRestDtoMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class BusinessPartnerRestDtoMapperTest {

    private final BusinessPartnerRestDtoMapper mapperUnderTest;

    @Test
    void toValueObject_whenCompanyRecipientDetailsAreAbsent_thenPreserveNullLanguageAndAddress() {
        final var response = BusinessPartnerResponseDto.builder()
                .id("1000037840")
                .businessPartnerType("2")
                .company(new BusinessPartnerResponseDto.Company("DemoCompany", null, null))
                .build();

        final var businessPartner = mapperUnderTest.toValueObject(response);

        assertThat(businessPartner.company().name()).isEqualTo("DemoCompany");
        assertThat(businessPartner.correspondenceLanguage()).isNull();
        assertThat(businessPartner.address()).isNull();
    }

    @Test
    void toValueObject_whenPassResponseDto_thenMapCorrectToValueObject() {
        final BusinessPartnerResponseDto businessPartnerResponseDto = createBusinessPartnerResponseDto();
        final BusinessPartner result = mapperUnderTest.toValueObject(businessPartnerResponseDto);
        assertThat(result.id()).isEqualTo(businessPartnerResponseDto.id());
        assertThat(result.businessPartnerType().getId()).isEqualTo(businessPartnerResponseDto.businessPartnerType());
        assertThat(result.person()).isNull();
        assertCompany(result, businessPartnerResponseDto);
        assertAddress(result, businessPartnerResponseDto);
        assertThat(result.phoneNumber()).isEqualTo(businessPartnerResponseDto.phoneNumber());
        assertThat(result.phoneNumberCountryCode()).isEqualTo(businessPartnerResponseDto.phoneNumberCountryCode());
        assertThat(result.email()).isEqualTo(businessPartnerResponseDto.email());
        assertThat(result.correspondenceLanguage()).isEqualTo(businessPartnerResponseDto.correspondenceLanguage());
        assertThat(result.taxNumber()).isEqualTo(businessPartnerResponseDto.taxNumber());
        assertThat(result.segmentation()).isEqualTo(businessPartnerResponseDto.segmentation());
        assertThat(result.deleted()).isEqualTo(businessPartnerResponseDto.isDeleted());
    }

    private void assertCompany(final BusinessPartner result, final BusinessPartnerResponseDto businessPartnerResponseDto) {
        assertThat(result.company()).isNotNull();
        assertThat(result.company().name()).isEqualTo(businessPartnerResponseDto.company().name());
        assertThat(result.company().companyIds()).hasSize(1);
        assertThat(result.company().companyIds().getFirst().id()).isEqualTo(businessPartnerResponseDto.company().companyIds().getFirst().id());
        assertThat(result.company().companyIds().getFirst().type()).isEqualTo(businessPartnerResponseDto.company().companyIds().getFirst().type());
        assertThat(result.company().legalForm()).isEqualTo(businessPartnerResponseDto.company().legalForm());
        assertThat(result.company().legalForm()).isEqualTo(businessPartnerResponseDto.company().legalForm());
    }

    private void assertAddress(final BusinessPartner result, final BusinessPartnerResponseDto businessPartnerResponseDto) {
        assertThat(result.address().street()).isEqualTo(businessPartnerResponseDto.address().street());
        assertThat(result.address().number()).isEqualTo(businessPartnerResponseDto.address().number());
        assertThat(result.address().zipCode()).isEqualTo(businessPartnerResponseDto.address().zipCode());
        assertThat(result.address().city()).isEqualTo(businessPartnerResponseDto.address().city());
        assertThat(result.address().region()).isEqualTo(businessPartnerResponseDto.address().region());
        assertThat(result.address().country()).isEqualTo(businessPartnerResponseDto.address().country());
        assertThat(result.address().coName()).isEqualTo(businessPartnerResponseDto.address().coName());
        assertThat(result.address().addressType()).isEqualTo(businessPartnerResponseDto.address().addressType());
        assertThat(result.address().postOfficeBox().number()).isEqualTo(businessPartnerResponseDto.address().postOfficeBox().number());
        assertThat(result.address().postOfficeBox().city()).isEqualTo(businessPartnerResponseDto.address().postOfficeBox().city());
        assertThat(result.address().postOfficeBox().zipCode()).isEqualTo(businessPartnerResponseDto.address().postOfficeBox().zipCode());
    }

    @Test
    void mapToBusinessPartnerType_whenTypeNumberOne_thenMapToPersonOtherwiseCompany() {
        assertThat(mapperUnderTest.mapToBusinessPartnerTyp("1")).isEqualTo(BusinessPartner.BusinessPartnerType.PERSON);
        assertThat(mapperUnderTest.mapToBusinessPartnerTyp("2")).isEqualTo(BusinessPartner.BusinessPartnerType.COMPANY);
        assertThat(mapperUnderTest.mapToBusinessPartnerTyp("43")).isEqualTo(BusinessPartner.BusinessPartnerType.COMPANY);
    }

    private BusinessPartnerResponseDto createBusinessPartnerResponseDto() {
        return BusinessPartnerResponseDto.builder()
                                         .id("id")
                                         .businessPartnerType("2")
                                         .person(null)
                                         .company(new BusinessPartnerResponseDto.Company("bober-company",
                                                                                         List.of(new BusinessPartnerResponseDto.Company.CompanyId("companyId", "companyType")),
                                                                                         "legalForm"))
                                         .address(BusinessPartnerResponseDto.Address.builder()
                                                                                    .street("street")
                                                                                    .number("11b")
                                                                                    .zipCode("3045")
                                                                                    .city("Warshau")
                                                                                    .region("region")
                                                                                    .country("polska")
                                                                                    .coName("coName")
                                                                                    .addressType("addressType")
                                                                                    .postOfficeBox(new BusinessPartnerResponseDto.Address.PostOfficeBox("14c", "warshau", "3866"))
                                                                                    .build())
                                         .phoneNumber("121234")
                                         .phoneNumberCountryCode("+41")
                                         .email("boberCompany@company.pl")
                                         .correspondenceLanguage("DE")
                                         .taxNumber("taxNumber")
                                         .segmentation("segmentation")
                                         .isDeleted(true)
                                         .build();
    }
}
