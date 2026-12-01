package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisOption;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType;
import ch.admin.bazg.prezius.common.publicEnum.OrderStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Component
public class AnalysisOrderGenerator {

    private final AnalysisPositionGenerator analysisPositionGenerator = new AnalysisPositionGenerator();

    public AnalysisOrder generate() {
        return this.generate(null);
    }

    public AnalysisOrder generate(final Function<AnalysisOrder.AnalysisOrderBuilder, AnalysisOrder.AnalysisOrderBuilder> decorator) {
        final var order = new AnalysisOrder(
                UUID.randomUUID(), "order-".concat(UUID.randomUUID().toString()),
                ControlOffice.ZEMK, "100310", null,
                List.of(analysisPositionGenerator.generate()), "clientReference",
                AnalysisType.CONFORMITY_EVALUATION, AnalysisOption.CONTAMINATED_SOLUTION, OrderStatus.SENT,
                true, true, false, false
        );
        if (decorator != null) {
            return decorator.apply(order.toBuilder()).build();
        }
        return order;
    }
}
