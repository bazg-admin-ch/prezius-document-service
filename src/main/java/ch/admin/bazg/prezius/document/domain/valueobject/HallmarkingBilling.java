package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.HallmarkingType;
import lombok.Builder;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Builder(toBuilder = true)
public record HallmarkingBilling(
        UUID orderId,
        String orderBusinessId,
        ControlOffice office,
        String businessPartnerId,
        String intermediaryBusinessPartnerId,
        List<BillingPosition> billingPositions,
        BigDecimal acceptanceFee,
        BigDecimal shippingFee,
        HourlyRatePrice onSiteControlHallmarkingFee,
        HourlyRatePrice onSiteTransferFee,
        BigDecimal transferFee,
        HourlyRatePrice packingFee,
        HourlyRatePrice complaintControlFee,
        BigDecimal additionalContractFee,
        BigDecimal totalCostNoVat,
        BigDecimal totalCostWithVat,
        Vat vat) {
    @Builder(toBuilder = true)
    public record BillingPosition(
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
            HallmarkingType hallmarkingType,
            AggregatedHallmarkingMethod hallmarkingMethod,
            BigDecimal pricePerPiece,
            BigDecimal price) {}

    @Builder
    public record Vat(
            BigDecimal vatSubjectAmount,
            BigDecimal vatPercent,
            BigDecimal vatAmount) {}

    @Builder
    public record HourlyRatePrice(
            BigDecimal totalPrice,
            BigDecimal hours) {}

    public enum AggregatedHallmarkingMethod {
        MECHANICAL,
        LASER,
        BOTH
    }
}
