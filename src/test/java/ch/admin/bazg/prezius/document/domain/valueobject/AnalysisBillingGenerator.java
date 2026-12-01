package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Metal;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

@Component
public class AnalysisBillingGenerator {
    private final AnalysisBillingPositionGenerator positionGenerator = new AnalysisBillingPositionGenerator();

    public AnalysisBilling generate() {
        return this.generate(null);
    }

    public AnalysisBilling generate(final Function<AnalysisBilling.AnalysisBillingBuilder, AnalysisBilling.AnalysisBillingBuilder> decorator) {
        final var position1 = positionGenerator.generate();
        final var position2 = positionGenerator.generate(p -> p.positionNumber(2));
        final var packingFee = new AnalysisBilling.HourlyPriceRate(new BigDecimal("12.5"), new BigDecimal("0.25"));
        final var vat = new AnalysisBilling.Vat(new BigDecimal("102.50"), new BigDecimal("8.10"), new BigDecimal("6.00"));

        final var billing = new AnalysisBilling(
                "order-business-id", ControlOffice.BASC, "bp1", "intermediaryBp1", List.of(position1, position2), new BigDecimal("22.00"), packingFee,
                List.of(Metal.GOLD, Metal.SILVER), new BigDecimal("102.50"), new BigDecimal("108.50"), vat, AnalysisType.DETERMINATION_ON_MELTING_POINT, null, "clientRef"
        );
        if (decorator != null) {
            return decorator.apply(billing.toBuilder()).build();
        }
        return billing;
    }
}
