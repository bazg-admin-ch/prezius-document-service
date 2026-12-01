package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.HallmarkingType;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.function.Function;

public class HallmarkingBillingPositionGenerator {
    public HallmarkingBilling.BillingPosition generate() {
        return this.generate(null);
    }

    public HallmarkingBilling.BillingPosition generate(
            final Function<HallmarkingBilling.BillingPosition.BillingPositionBuilder, HallmarkingBilling.BillingPosition.BillingPositionBuilder> decorator) {
        final var billingPosition = new HallmarkingBilling.BillingPosition(
                UUID.randomUUID(), 1, GoodsType.JEWELRY, true, true, false, false,
                1, 15, "clientRef", HallmarkingType.SINGLE_INTERNATIONAL,
                HallmarkingBilling.AggregatedHallmarkingMethod.LASER, new BigDecimal("10.00"), new BigDecimal("150.00")
        );
        if (decorator != null) {
            return decorator.apply(billingPosition.toBuilder()).build();
        }
        return billingPosition;
    }
}
