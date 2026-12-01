package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.HallmarkingType;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {HallmarkingBillingPublicRestDtoMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class HallmarkingBillingPublicRestDtoMapperTest {

    private final HallmarkingBillingPublicRestDtoMapper mapperUnderTest;

    @Test
    void toValueObject_whenPassgetFinalizedHallmarkingBillingResponseDto_thenMapCorrectToHallmarkingBilling() {
        final GetFinalizedHallmarkingBillingResponseDto getFinalizedHallmarkingBillingResponseDto = createGetFinalizedHallmarkingBillingResponseDto();
        final HallmarkingBilling resultedValueObject = mapperUnderTest.toValueObject(getFinalizedHallmarkingBillingResponseDto);

        assertThat(resultedValueObject).usingRecursiveComparison().isEqualTo(getFinalizedHallmarkingBillingResponseDto);
    }

    private GetFinalizedHallmarkingBillingResponseDto createGetFinalizedHallmarkingBillingResponseDto() {
        return GetFinalizedHallmarkingBillingResponseDto.builder()
                                                        .orderId(UUID.randomUUID())
                                                        .orderBusinessId("orderBusinessId")
                                                        .office(ControlOffice.BASC)
                                                        .businessPartnerId("bpId")
                                                        .intermediaryBusinessPartnerId("intermediaryId")
                                                        .billingPositions(List.of(createBillingPosition()))
                                                        .acceptanceFee(BigDecimal.ONE)
                                                        .shippingFee(BigDecimal.ONE)
                                                        .onSiteControlHallmarkingFee(
                                                                new GetFinalizedHallmarkingBillingResponseDto.HourlyRatePriceDto(
                                                                        BigDecimal.ONE, BigDecimal.ONE))
                                                        .onSiteTransferFee(
                                                                new GetFinalizedHallmarkingBillingResponseDto.HourlyRatePriceDto(
                                                                        BigDecimal.ZERO, BigDecimal.ZERO))
                                                        .transferFee(BigDecimal.TEN)
                                                        .packingFee(
                                                                new GetFinalizedHallmarkingBillingResponseDto.HourlyRatePriceDto(
                                                                        BigDecimal.ZERO, BigDecimal.ZERO))
                                                        .complaintControlFee(
                                                                new GetFinalizedHallmarkingBillingResponseDto.HourlyRatePriceDto(
                                                                        BigDecimal.ZERO, BigDecimal.ZERO))
                                                        .additionalContractFee(BigDecimal.TEN)
                                                        .totalCostNoVat(BigDecimal.TEN)
                                                        .totalCostWithVat(BigDecimal.TEN)
                                                        .vat(new GetFinalizedHallmarkingBillingResponseDto.VatDto(BigDecimal.TEN,
                                                                                                                  BigDecimal.TEN,
                                                                                                                  BigDecimal.TEN))
                                                        .build();
    }

    private GetFinalizedHallmarkingBillingResponseDto.BillingPositionDto createBillingPosition() {
        return GetFinalizedHallmarkingBillingResponseDto.BillingPositionDto.builder()
                                                                           .id(UUID.randomUUID())
                                                                           .positionNumber(1)
                                                                           .goodsType(GoodsType.JEWELRY)
                                                                           .silver(true)
                                                                           .gold(true)
                                                                           .palladium(true)
                                                                           .platinum(true)
                                                                           .notContestedBatchCount(1)
                                                                           .notContestedPieceCount(12)
                                                                           .clientReference("clientReference")
                                                                           .hallmarkingMethod(
                                                                                   GetFinalizedHallmarkingBillingResponseDto.AggregatedHallmarkingMethod.MECHANICAL)
                                                                           .hallmarkingType(HallmarkingType.DOUBLE)
                                                                           .pricePerPiece(BigDecimal.TEN)
                                                                           .price(BigDecimal.valueOf(120.00))
                                                                           .build();
    }
}
