package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.dto.HallmarkingOrderPublicRestDto;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {HallmarkingPositionPublicRestDtoMapper.class})
interface HallmarkingOrderPublicRestDtoMapper {

    HallmarkingOrder toModel(HallmarkingOrderPublicRestDto hallmarkingOrderPublicRestDto);
}
