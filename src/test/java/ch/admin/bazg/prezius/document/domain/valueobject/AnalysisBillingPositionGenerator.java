package ch.admin.bazg.prezius.document.domain.valueobject;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.function.Function;

@Component
public class AnalysisBillingPositionGenerator {
    public AnalysisBilling.AnalysisBillingPosition generate() {
        return this.generate(null);
    }

    public AnalysisBilling.AnalysisBillingPosition generate(final Function<AnalysisBilling.AnalysisBillingPosition.AnalysisBillingPositionBuilder, AnalysisBilling.AnalysisBillingPosition.AnalysisBillingPositionBuilder> decorator) {
        final var billingPosition = new AnalysisBilling.AnalysisBillingPosition(
                UUID.randomUUID(), 1, new BigDecimal("40.00"), "description"
        );
        if (decorator != null) {
            return decorator.apply(billingPosition.toBuilder()).build();
        }
        return billingPosition;
    }
}
