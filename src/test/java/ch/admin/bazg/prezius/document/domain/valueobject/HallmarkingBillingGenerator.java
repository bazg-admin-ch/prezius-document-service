package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

public class HallmarkingBillingGenerator {
    private final HallmarkingBillingPositionGenerator positionGenerator = new HallmarkingBillingPositionGenerator();

    public HallmarkingBilling generate() {
        return this.generate(null);
    }

    public HallmarkingBilling generate(final Function<HallmarkingBilling.HallmarkingBillingBuilder, HallmarkingBilling.HallmarkingBillingBuilder> decorator) {
        final var position1 = positionGenerator.generate();
        final var vat = new HallmarkingBilling.Vat(new BigDecimal("102.50"), new BigDecimal("8.10"), new BigDecimal("6.00"));

        final var billing = new HallmarkingBilling(UUID.randomUUID(),
                                                   "order-business-id", ControlOffice.ZEMK, "bp1", "intermediaryBp1", List.of(position1), new BigDecimal("22.00"),
                                                   new BigDecimal("22.00"), createHourlyRatePrice("12.5", "0.25"), createHourlyRatePrice("12.5", "0.25"), new BigDecimal("2.50"),
                                                   createHourlyRatePrice("12.5", "0.25"), createHourlyRatePrice("12.5", "0.25"), new BigDecimal("102.50"), new BigDecimal("100.00"),
                                                   new BigDecimal("108.50"), vat);

        if (decorator != null) {
            return decorator.apply(billing.toBuilder()).build();
        }
        return billing;
    }

    private HallmarkingBilling.HourlyRatePrice createHourlyRatePrice(final String totalPrice, final String hours) {
        return new HallmarkingBilling.HourlyRatePrice(new BigDecimal(totalPrice), new BigDecimal(hours));
    }
}
