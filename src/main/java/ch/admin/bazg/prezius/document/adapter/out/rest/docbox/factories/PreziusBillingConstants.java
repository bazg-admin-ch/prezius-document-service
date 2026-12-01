package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import java.math.BigDecimal;

public class PreziusBillingConstants {

    // TODO: Use a Spring Cloud Config service to share config between billing and document services

    private PreziusBillingConstants() {
        throw new IllegalStateException("PreziusBillingConstants must not be instantiated");
    }

    public static final BigDecimal TRANSFER_FEE = new BigDecimal("270.00");
    public static final BigDecimal ON_SITE_HALLMARKING_FEE_HOURLY_RATE = new BigDecimal("90.00");
    public static final BigDecimal ON_SITE_TRANSFER_FEE_HOURLY_RATE = new BigDecimal("90.00");
    public static final BigDecimal PACKING_FEE_HOURLY_RATE = new BigDecimal("90.00");
    public static final BigDecimal COMPLAINT_CONTROL_FEE_HOURLY_RATE = new BigDecimal("135.00");
}
