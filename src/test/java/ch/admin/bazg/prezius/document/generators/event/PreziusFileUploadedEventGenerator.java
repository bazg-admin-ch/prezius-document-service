package ch.admin.bazg.prezius.document.generators.event;

import ch.admin.bazg.prezius.PreziusFileUploadedEvent;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class PreziusFileUploadedEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusFileUploadedEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusFileUploadedEvent generate() {
        return this.randomGenerator.nextObject(PreziusFileUploadedEvent.class);
    }

    public PreziusFileUploadedEvent generate(Consumer<PreziusFileUploadedEvent> eventDecorator) {
        final PreziusFileUploadedEvent event = this.randomGenerator.nextObject(PreziusFileUploadedEvent.class);
        if (eventDecorator != null) {
            eventDecorator.accept(event);
        }
        return event;
    }

}
