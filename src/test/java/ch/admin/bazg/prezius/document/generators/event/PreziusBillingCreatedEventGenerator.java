package ch.admin.bazg.prezius.document.generators.event;

import ch.admin.bazg.prezius.BillingCreatedBusinessPartnerReference;
import ch.admin.bazg.prezius.BillingCreatedInvoiceReference;
import ch.admin.bazg.prezius.BillingCreatedOrderReference;
import ch.admin.bazg.prezius.BillingType;
import ch.admin.bazg.prezius.PreziusBillingCreatedEvent;
import ch.admin.bazg.prezius.PreziusBillingCreatedEventReferences;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PreziusBillingCreatedEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusBillingCreatedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusBillingCreatedEvent generate() {
        return generate(BillingType.HALLMARKING_ORDER);
    }

    public PreziusBillingCreatedEvent generate(final BillingType billingType) {

        final var generatedEvent = this.randomGenerator.nextObject(PreziusBillingCreatedEvent.class);
        generatedEvent.setReferences(PreziusBillingCreatedEventReferences
                .newBuilder()
                .setOrderReference(
                        BillingCreatedOrderReference
                                .newBuilder()
                                .setBillableId(UUID.randomUUID().toString())
                                .setBillableBusinessId("order-business-id")
                                .setType(billingType.name())
                                .setBillingType(billingType)
                                .build()
                )
                .setBusinessPartnerReference(
                        BillingCreatedBusinessPartnerReference
                                .newBuilder()
                                .setBusinessPartnerId(UUID.randomUUID().toString())
                                .setControlOffice("BAZG")
                                .build()
                )
                .setInvoiceReference(
                        BillingCreatedInvoiceReference
                                .newBuilder()
                                .setInvoiceId((String) null)
                                .build()
                ).build());
        return generatedEvent;
    }

}
