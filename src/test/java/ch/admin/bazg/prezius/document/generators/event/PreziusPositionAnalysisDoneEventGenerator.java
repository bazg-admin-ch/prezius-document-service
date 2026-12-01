package ch.admin.bazg.prezius.document.generators.event;

import ch.admin.bazg.prezius.PreziusPositionAnalysisDoneEvent;
import org.jeasy.random.EasyRandom;
import org.jeasy.random.EasyRandomParameters;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class PreziusPositionAnalysisDoneEventGenerator {

    private final EasyRandom randomGenerator;

    public PreziusPositionAnalysisDoneEventGenerator() {
        final EasyRandomParameters parameters = new EasyRandomParameters();
        parameters.collectionSizeRange(0, 0);
        parameters.stringLengthRange(5, 9);
        this.randomGenerator = new EasyRandom(parameters);
    }

    public PreziusPositionAnalysisDoneEvent generate() {
        return this.generate(null);
    }

    public PreziusPositionAnalysisDoneEvent generate(final Consumer<PreziusPositionAnalysisDoneEvent> eventDecorator) {
        final PreziusPositionAnalysisDoneEvent event = this.randomGenerator.nextObject(PreziusPositionAnalysisDoneEvent.class);
        if (eventDecorator != null) {
            eventDecorator.accept(event);
        }
        return event;
    }

}
