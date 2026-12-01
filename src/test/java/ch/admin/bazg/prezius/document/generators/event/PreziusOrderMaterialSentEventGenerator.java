package ch.admin.bazg.prezius.document.generators.event;

import ch.admin.bazg.prezius.OrderMaterialSentReference;
import ch.admin.bazg.prezius.OrderReference;
import ch.admin.bazg.prezius.PreziusOrderMaterialSentEvent;
import ch.admin.bazg.prezius.PreziusOrderMaterialSentEventReferences;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PreziusOrderMaterialSentEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusOrderMaterialSentEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusOrderMaterialSentEvent generate() {
        final var generatedEvent = this.randomGenerator.nextObject(PreziusOrderMaterialSentEvent.class);
        generatedEvent.setReferences(PreziusOrderMaterialSentEventReferences
                .newBuilder()
                .setOrderReference(OrderReference
                        .newBuilder()
                        .setOrderId("order-business-id")
                        .setType("HALLMARKING")
                        .build()
                ).setOrderRef(OrderMaterialSentReference
                        .newBuilder()
                        .setOrderId(UUID.randomUUID().toString())
                        .setOrderBusinessId("order-business-id")
                        .build()
                ).build());
        return generatedEvent;
    }

}
