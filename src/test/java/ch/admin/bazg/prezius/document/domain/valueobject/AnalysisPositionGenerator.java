package ch.admin.bazg.prezius.document.domain.valueobject;

import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Function;

@Component
public class AnalysisPositionGenerator {

    public AnalysisPosition generate() {
        return this.generate(null);
    }

    public AnalysisPosition generate(final Function<AnalysisPosition.AnalysisPositionBuilder, AnalysisPosition.AnalysisPositionBuilder> decorator) {
        final var position = new AnalysisPosition(
                UUID.randomUUID(), UUID.randomUUID(), "123",
                1, "description"
        );
        if (decorator != null) {
            return decorator.apply(position.toBuilder()).build();
        }
        return position;
    }
}
