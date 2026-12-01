package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.HallmarkingType;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Builder
record GetFinalizedHallmarkingBillingResponseDto(
    UUID orderId,
    String orderBusinessId,
    ControlOffice office,
    String businessPartnerId,
    String intermediaryBusinessPartnerId,
    List<BillingPositionDto> billingPositions,
    BigDecimal acceptanceFee,
    BigDecimal shippingFee,
    HourlyRatePriceDto onSiteControlHallmarkingFee,
    HourlyRatePriceDto onSiteTransferFee,
    BigDecimal transferFee,
    HourlyRatePriceDto packingFee,
    HourlyRatePriceDto complaintControlFee,
    BigDecimal additionalContractFee,
    BigDecimal totalCostNoVat,
    BigDecimal totalCostWithVat,
    VatDto vat) {
    @Builder
    record BillingPositionDto(
        UUID id,
        int positionNumber,
        GoodsType goodsType,
        boolean silver,
        boolean gold,
        boolean platinum,
        boolean palladium,
        int notContestedBatchCount,
        int notContestedPieceCount,
        String clientReference,
        AggregatedHallmarkingMethod hallmarkingMethod,
        HallmarkingType hallmarkingType,
        BigDecimal pricePerPiece,
        BigDecimal price) {}

    record VatDto(
        BigDecimal vatSubjectAmount,
        BigDecimal vatPercent,
        BigDecimal vatAmount) {}
    @Builder
    record HourlyRatePriceDto(
            BigDecimal totalPrice,
            BigDecimal hours) {}

    enum AggregatedHallmarkingMethod {
        MECHANICAL,
        LASER,
        BOTH
    }
}
