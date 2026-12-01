package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import lombok.Builder;

import java.util.UUID;

@Builder(toBuilder = true)
public record HallmarkingPosition(
        UUID id,
        UUID orderId,
        String orderBusinessId,
        int number,
        int batchCount,
        int pieceCount,
        GoodsType goodsType,
        boolean ag,
        boolean au,
        boolean pd,
        boolean pt,
        String clientReference,
        String tool
) {}
