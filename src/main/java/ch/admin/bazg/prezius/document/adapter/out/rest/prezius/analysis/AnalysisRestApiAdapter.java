package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.analysis;

import ch.admin.bazg.prezius.document.application.ports.out.GetTestReportNumberPort;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.UUID;

@Component
@Profile("!mock-restclient")
@RequiredArgsConstructor
class AnalysisRestApiAdapter implements GetTestReportNumberPort {

    @Qualifier("preziusAnalysisRestClient")
    private final RestClient restClient;

    @Override
    @Retryable
    public String getTestReportNumber(final UUID positionId) {
        final GetTestReportNumberResponseDto responseDto = restClient
                .get()
                .uri(uriBuilder -> uriBuilder.path("/api/public/positions/{positionId}/test-report-number")
                                             .build(positionId.toString()))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<GetTestReportNumberResponseDto>() {});

        return Optional.ofNullable(responseDto)
                .map(GetTestReportNumberResponseDto::testReportNumber)
                .orElse(null);
    }
}
