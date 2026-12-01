package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order.analysis;

import ch.admin.bazg.prezius.common.dto.AnalysisOrderPublicRestDto;
import ch.admin.bazg.prezius.common.dto.AnalysisPositionPublicRestDto;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPosition;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
interface PublicAnalysisOrderResponseDtoMapper {

    AnalysisOrder toModel(AnalysisOrderPublicRestDto analysisOrderPublicRestDto);

    List<AnalysisPosition> toPositionModelList(List<AnalysisPositionPublicRestDto> analysisPositionPublicRestDtoList);

    AnalysisPosition toPositionModel(AnalysisPositionPublicRestDto analysisPositionPublicRestDto);
}
