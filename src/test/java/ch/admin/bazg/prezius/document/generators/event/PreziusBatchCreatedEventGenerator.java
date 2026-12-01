package ch.admin.bazg.prezius.document.generators.event;

import ch.admin.bazg.prezius.BatchCreatedOrderReference;
import ch.admin.bazg.prezius.BatchReference;
import ch.admin.bazg.prezius.ControlOfficeReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusBatchCreatedEventReferences;
import ch.admin.bazg.prezius.v2.BusinessPartnerReference;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PreziusBatchCreatedEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusBatchCreatedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusBatchCreatedEvent generate() {
        final var generatedEvent = this.randomGenerator.nextObject(PreziusBatchCreatedEvent.class);
        generatedEvent.setReferences(PreziusBatchCreatedEventReferences
                .newBuilder()
                .setOrderReference(
                        OrderReference
                                .newBuilder()
                                .setOrderId("order-business-id")
                                .build()
                ).setBatchReference(
                        BatchReference
                                .newBuilder()
                                .setBatchId("batch-id")
                                .build()
                ).setOrderRef(
                        BatchCreatedOrderReference
                                .newBuilder()
                                .setOrderId(UUID.randomUUID().toString())
                                .setOrderBusinessId("order-business-id")
                                .setType("HALLMARKING")
                                .build()
                ).setBusinessPartnerAndIntermediaryReference(
                        BusinessPartnerReference
                                .newBuilder()
                                .setBusinessPartnerId("order-business-id")
                                .build()
                ).setControlOfficeReference(
                        ControlOfficeReference
                                .newBuilder()
                                .setControlOffice("ZEMK")
                                .build()
                ).build());
        return generatedEvent;
    }

}
