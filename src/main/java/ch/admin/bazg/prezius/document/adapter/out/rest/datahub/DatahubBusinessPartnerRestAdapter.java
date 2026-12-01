package ch.admin.bazg.prezius.document.adapter.out.rest.datahub;

import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
@AutoConfigureAfter(MockDataHubBusinessPartnerRestAdapter.class)
@ConditionalOnMissingBean(MockDataHubBusinessPartnerRestAdapter.class)
@RequiredArgsConstructor
class DatahubBusinessPartnerRestAdapter implements GetBusinessPartnerPort {

    @Qualifier("preziusDatahubRestClient")
    private final RestClient restClient;

    private final BusinessPartnerRestDtoMapper businessPartnerRestDtoMapper;

    @Override
    @Retryable
    public Optional<BusinessPartner> getById(final String id) {
        final BusinessPartnerResponseDto[] response = restClient
                .post()
                .uri(uriBuilder -> uriBuilder.path("/").build())
                .body(List.of(id))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(BusinessPartnerResponseDto[].class);

        if (response == null || response.length == 0) {
            return Optional.empty();
        }
        return Arrays.stream(response)
                     .map(businessPartnerRestDtoMapper::toValueObject)
                     .findFirst();
    }
}
