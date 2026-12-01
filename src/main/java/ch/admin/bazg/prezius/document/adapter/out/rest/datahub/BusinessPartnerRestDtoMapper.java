package ch.admin.bazg.prezius.document.adapter.out.rest.datahub;

import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
interface BusinessPartnerRestDtoMapper {
    String PERSON_NUMBER_TYPE = "1";

    @Mapping(source = "isDeleted", target = "deleted")
    @Mapping(source = "businessPartnerType", target = "businessPartnerType", qualifiedByName = "toBusinessPartnerTyp")
    BusinessPartner toValueObject(BusinessPartnerResponseDto businessPartnerResponseDto);

    @Named("toBusinessPartnerTyp")
    default BusinessPartner.BusinessPartnerType mapToBusinessPartnerTyp(final String typeNumber) {
        return PERSON_NUMBER_TYPE.equals(typeNumber) ? BusinessPartner.BusinessPartnerType.PERSON : BusinessPartner.BusinessPartnerType.COMPANY;
    }

}
