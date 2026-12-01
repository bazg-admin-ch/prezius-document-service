package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface HallmarkingBillingPublicRestDtoMapper {

    HallmarkingBilling toValueObject(GetFinalizedHallmarkingBillingResponseDto responseDto);
}
