package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order.analysis.position;

import ch.admin.bazg.prezius.common.dto.AnalysisPositionPublicRestDto;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPosition;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface PublicAnalysisPositionResponseDtoMapper {


    AnalysisPosition toModel(AnalysisPositionPublicRestDto analysisPositionPublicRestDto);
}
