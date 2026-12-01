package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order.analysis.position;

import ch.admin.bazg.prezius.common.dto.AnalysisPositionPublicRestDto;
import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.document.application.ports.out.GetAnalysisPositionsPort;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPosition;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@Profile("!mock-restclient")
@RequiredArgsConstructor
class AnalysisPositionRestApiAdapter implements GetAnalysisPositionsPort {

    @Qualifier("preziusOrderRestClient")
    final RestClient restClient;
    private final PublicAnalysisPositionResponseDtoMapper publicAnalysisOrderResponseDtoMapper;

    @Override
    public AnalysisPosition getById(final UUID positionId) {
        final AnalysisPositionPublicRestDto responseDto = this.restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/public/analysis-positions/{positionId}")
                        .build(positionId)
                    )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(
                        HttpStatus.NOT_FOUND::equals,
                        (request, response) -> {
                            throw new PreziusNotFoundException("Position %s could not be found, REST returned 404".formatted(positionId));
                        })
                .body(AnalysisPositionPublicRestDto.class);
        
        return publicAnalysisOrderResponseDtoMapper.toModel(responseDto);
    }
}
