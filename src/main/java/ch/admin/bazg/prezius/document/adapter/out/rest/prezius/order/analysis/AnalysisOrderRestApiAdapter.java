package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order.analysis;

import ch.admin.bazg.prezius.common.dto.AnalysisOrderPublicRestDto;
import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.document.application.ports.external.GetAnalysisOrderPort;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
@Profile("!mock-restclient")
@RequiredArgsConstructor
class AnalysisOrderRestApiAdapter implements GetAnalysisOrderPort {

    @Qualifier("preziusOrderRestClient")
    final RestClient restClient;
    private final PublicAnalysisOrderResponseDtoMapper publicAnalysisOrderResponseDtoMapper;

    @Override
    @Retryable
    public AnalysisOrder getById(final UUID orderId) {
        final AnalysisOrderPublicRestDto responseDto = this.restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/public/analysis-orders/{orderId}")
                        .build(orderId)
                    )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(
                        HttpStatus.NOT_FOUND::equals,
                        (request, response) -> {
                            throw new PreziusNotFoundException("Order %s could not be found, REST returned 404".formatted(orderId));
                        })
                .body(AnalysisOrderPublicRestDto.class);
        return publicAnalysisOrderResponseDtoMapper.toModel(responseDto);
    }
}
