package ch.admin.bazg.prezius.document.domain.valueobject;


import ch.admin.bazg.prezius.common.domain.hallmark.HallmarkingMethod;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.HallmarkingLocation;
import ch.admin.bazg.prezius.common.publicEnum.OrderStatus;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
public record HallmarkingOrder(
        UUID id,
        String orderBusinessId,
        ControlOffice office,
        String businessPartnerId,
        String intermediaryBusinessPartnerId,
        List<HallmarkingPosition> positions,
        HallmarkingMethod hallmarkingMethod,
        HallmarkingLocation hallmarkingLocation,
        Boolean certifiedMaterial,
        Boolean swissPunching,
        Boolean internationalPunching,
        OrderStatus status
) {}
