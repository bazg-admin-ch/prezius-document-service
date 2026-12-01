package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Metal;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisOption;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType;
import ch.admin.bazg.prezius.common.dto.AnalysisBillingPublicRestDto;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisBilling;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {AnalysisBillingPublicRestDtoMapperImpl.class})
class AnalysisBillingPublicRestDtoMapperTest {

    @Autowired
    private AnalysisBillingPublicRestDtoMapper mapperUnderTest;

    @Test
    void toModel_whenInputPresent_thenMapToModel() {
        final var analysisBillingPositionPublicRestDto1 = new AnalysisBillingPublicRestDto.AnalysisBillingPositionPublicRestDto(UUID.randomUUID(), 1, new BigDecimal("24.50"), "description");
        final var analysisBillingPositionPublicRestDto2 = new AnalysisBillingPublicRestDto.AnalysisBillingPositionPublicRestDto(UUID.randomUUID(), 2, new BigDecimal("102.95"), "description");
        final var hourlyPriceRatePublicRestDto = new AnalysisBillingPublicRestDto.HourlyPriceRatePublicRestDto(new BigDecimal("60.00"), new BigDecimal("1.0"));
        final var totalCostNoVat = new BigDecimal("260.50");
        final AnalysisBillingPublicRestDto.VatPublicRestDto vatPublicRestDto = new AnalysisBillingPublicRestDto.VatPublicRestDto(totalCostNoVat, new BigDecimal("8.1"), new BigDecimal("21.10"));
        final var totalCostWithVat = totalCostNoVat.add(vatPublicRestDto.vatAmount());

        final var analysisBillingPublicRestDto = new AnalysisBillingPublicRestDto(
                "order-business-id", ControlOffice.BASC, "bp1", "iBp2", List.of(analysisBillingPositionPublicRestDto1, analysisBillingPositionPublicRestDto2), new BigDecimal("15.00"),
                hourlyPriceRatePublicRestDto, List.of(Metal.GOLD, Metal.PLATINUM), totalCostNoVat, totalCostWithVat, vatPublicRestDto,
                AnalysisType.DETERMINATION_ON_MELTING_POINT, AnalysisOption.CONTAMINATED_SOLUTION, "clientRef"
        );

        final AnalysisBilling mapped = mapperUnderTest.toModel(analysisBillingPublicRestDto);

        assertThat(mapped.orderBusinessId()).isEqualTo(analysisBillingPublicRestDto.orderBusinessId());
        assertThat(mapped.office()).isEqualTo(analysisBillingPublicRestDto.office());
        assertThat(mapped.businessPartnerId()).isEqualTo(analysisBillingPublicRestDto.businessPartnerId());
        assertThat(mapped.intermediaryBusinessPartnerId()).isEqualTo(analysisBillingPublicRestDto.intermediaryBusinessPartnerId());
        assertThat(mapped.metals()).isEqualTo(analysisBillingPublicRestDto.metals());
        compareBillingPosition(mapped.billingPositions().getFirst(), analysisBillingPublicRestDto.billingPositions().getFirst());
        compareBillingPosition(mapped.billingPositions().getLast(), analysisBillingPublicRestDto.billingPositions().getLast());
        assertThat(mapped.shippingFee()).isEqualTo(analysisBillingPublicRestDto.shippingFee());
        compareHourlyPriceRate(mapped.packingFee(), analysisBillingPublicRestDto.packingFee());
        assertThat(mapped.metals()).isEqualTo(analysisBillingPublicRestDto.metals());
        assertThat(mapped.totalCostNoVat()).isEqualTo(analysisBillingPublicRestDto.totalCostNoVat());
        assertThat(mapped.totalCostWithVat()).isEqualTo(analysisBillingPublicRestDto.totalCostWithVat());
        compareVat(mapped.vat(), analysisBillingPublicRestDto.vat());
        assertThat(mapped.analysisType()).isEqualTo(analysisBillingPublicRestDto.analysisType());
        assertThat(mapped.analysisOption()).isEqualTo(analysisBillingPublicRestDto.analysisOption());
        assertThat(mapped.clientReference()).isEqualTo(analysisBillingPublicRestDto.clientReference());
    }

    private void compareBillingPosition(AnalysisBilling.AnalysisBillingPosition position, AnalysisBillingPublicRestDto.AnalysisBillingPositionPublicRestDto positionPublicRestDto) {
        assertThat(position.id()).isEqualTo(positionPublicRestDto.id());
        assertThat(position.positionNumber()).isEqualTo(positionPublicRestDto.positionNumber());
        assertThat(position.price()).isEqualTo(positionPublicRestDto.price());
        assertThat(position.description()).isEqualTo(positionPublicRestDto.description());
    }

    private void compareHourlyPriceRate(AnalysisBilling.HourlyPriceRate hourlyPriceRate, AnalysisBillingPublicRestDto.HourlyPriceRatePublicRestDto hourlyPriceRatePublicRestDto) {
        assertThat(hourlyPriceRate.hours()).isEqualTo(hourlyPriceRatePublicRestDto.hours());
        assertThat(hourlyPriceRate.totalPrice()).isEqualTo(hourlyPriceRatePublicRestDto.totalPrice());
    }

    private void compareVat(AnalysisBilling.Vat vat, AnalysisBillingPublicRestDto.VatPublicRestDto vatPublicRestDto) {
        assertThat(vat.vatAmount()).isEqualTo(vatPublicRestDto.vatAmount());
        assertThat(vat.vatPercent()).isEqualTo(vatPublicRestDto.vatPercent());
        assertThat(vat.vatSubjectAmount()).isEqualTo(vatPublicRestDto.vatSubjectAmount());
    }
}
