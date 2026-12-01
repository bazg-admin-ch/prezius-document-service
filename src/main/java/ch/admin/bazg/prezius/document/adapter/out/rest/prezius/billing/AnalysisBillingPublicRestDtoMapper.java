package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import ch.admin.bazg.prezius.common.dto.AnalysisBillingPublicRestDto;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBilling;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface AnalysisBillingPublicRestDtoMapper {

    AnalysisBilling toModel(AnalysisBillingPublicRestDto analysisBillingPublicRestDto);
}
