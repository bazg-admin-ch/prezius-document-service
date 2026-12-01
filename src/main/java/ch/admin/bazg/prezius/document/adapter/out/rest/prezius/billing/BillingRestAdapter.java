package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import ch.admin.bazg.prezius.common.dto.AnalysisBillingPublicRestDto;
import ch.admin.bazg.prezius.common.exceptions.PreziusNotFoundException;
import ch.admin.bazg.prezius.document.application.ports.out.GetAnalysisBillingPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetHallmarkingBillingPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetInvoicePort;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;
import ch.admin.bazg.prezius.document.domain.valueobject.Invoice;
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
class BillingRestAdapter implements GetAnalysisBillingPort, GetHallmarkingBillingPort, GetInvoicePort {

    @Qualifier("preziusBillingRestClient")
    private final RestClient restClient;
    private final AnalysisBillingPublicRestDtoMapper analysisBillingPublicRestDtoMapper;
    private final HallmarkingBillingPublicRestDtoMapper hallmarkingBillingPublicRestDtoMapper;
    private final InvoicePublicRestDtoMapper invoicePublicRestDtoMapper;

    @Override
    @Retryable
    public AnalysisBilling getAnalysisBilling(final UUID orderId) {
        final AnalysisBillingPublicRestDto responseDto = this.restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/public/analysis-orders/{orderId}/billings")
                        .build(orderId)
                )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(
                        HttpStatus.NOT_FOUND::equals,
                        (request, response) -> {
                            throw new PreziusNotFoundException("Analysis billing %s could not be found, REST returned 404".formatted(orderId));
                        })
                .body(AnalysisBillingPublicRestDto.class);

        return analysisBillingPublicRestDtoMapper.toModel(responseDto);
    }

    @Override
    @Retryable
    public HallmarkingBilling getHallmarkingBilling(UUID orderId) {
        final GetFinalizedHallmarkingBillingResponseDto responseDto = this.restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/public/hallmarking-orders/{orderId}/billings")
                        .build(orderId)
                    )
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(
                        HttpStatus.NOT_FOUND::equals,
                        (request, response) -> {
                            throw new PreziusNotFoundException("Hallmarking billing %s could not be found, REST returned 404".formatted(orderId));
                        })
                .body(GetFinalizedHallmarkingBillingResponseDto.class);

        return hallmarkingBillingPublicRestDtoMapper.toValueObject(responseDto);
    }

    @Override
    @Retryable
    public Invoice getInvoice(final String invoiceId) {
        final InvoiceResponseDto responseDto = this.restClient
                .get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/public/invoices/{invoiceId}")
                        .build(invoiceId))
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(
                        HttpStatus.NOT_FOUND::equals,
                        (request, response) -> {
                            throw new PreziusNotFoundException("Invoice %s could not be found, REST returned 404".formatted(invoiceId));
                        })
                .body(InvoiceResponseDto.class);

        return invoicePublicRestDtoMapper.toValueObject(responseDto);
    }
}
