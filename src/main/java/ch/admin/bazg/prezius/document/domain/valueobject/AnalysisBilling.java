package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Metal;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisOption;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType;
import lombok.Builder;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Builder(toBuilder = true)
public record AnalysisBilling(
        String orderBusinessId,
        ControlOffice office,
        String businessPartnerId,
        String intermediaryBusinessPartnerId,
        List<AnalysisBillingPosition> billingPositions,
        BigDecimal shippingFee,
        HourlyPriceRate packingFee,
        List<Metal> metals,
        BigDecimal totalCostNoVat,
        BigDecimal totalCostWithVat,
        Vat vat,
        AnalysisType analysisType,
        AnalysisOption analysisOption,
        String clientReference) {

    public String metalsString() {
        return this.metals.stream()
                .map(Metal::getSymbol)
                .map(StringUtils::capitalize)
                .collect(Collectors.joining(" "));
    }

    @Builder(toBuilder = true)
    public record AnalysisBillingPosition(
            UUID id,
            int positionNumber,
            BigDecimal price,
            String description
    ) {}

    @Builder
    public record Vat(BigDecimal vatSubjectAmount, BigDecimal vatPercent, BigDecimal vatAmount) {}

    @Builder
    public record HourlyPriceRate(BigDecimal totalPrice, BigDecimal hours) {}

}
