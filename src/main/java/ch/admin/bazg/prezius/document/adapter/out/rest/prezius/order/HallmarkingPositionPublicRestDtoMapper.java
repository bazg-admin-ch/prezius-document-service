package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.dto.HallmarkingPositionPublicRestDto;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingPosition;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface HallmarkingPositionPublicRestDtoMapper {

    HallmarkingPosition toModel(HallmarkingPositionPublicRestDto hallmarkingPositionPublicRestDto);
}
