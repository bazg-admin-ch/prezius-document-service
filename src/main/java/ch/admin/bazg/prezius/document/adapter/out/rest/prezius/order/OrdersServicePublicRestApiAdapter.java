package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.dto.HallmarkingOrderPublicRestDto;
import ch.admin.bazg.prezius.common.orderPublicApiClient.PreziusOrderPublicApiClient;
import ch.admin.bazg.prezius.document.application.ports.out.GetHallmarkingOrdersPort;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
class OrdersServicePublicRestApiAdapter implements GetHallmarkingOrdersPort {

    private final PreziusOrderPublicApiClient preziusOrderPublicApiClient;
    private final HallmarkingOrderPublicRestDtoMapper hallmarkingOrderPublicRestDtoMapper;

    public HallmarkingOrder getOrderById(final UUID orderId) {
        final HallmarkingOrderPublicRestDto responseDto = this.preziusOrderPublicApiClient.fetchHallmarkingOrderById(orderId);
        return hallmarkingOrderPublicRestDtoMapper.toModel(responseDto);
    }

}
