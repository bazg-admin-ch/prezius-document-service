package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.hallmark.HallmarkingMethod;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.HallmarkingLocation;
import ch.admin.bazg.prezius.common.publicEnum.OrderStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Component
public class HallmarkingOrderGenerator {

    private final HallmarkingPositionGenerator hallmarkingPositionGenerator = new HallmarkingPositionGenerator();

    public HallmarkingOrder generate() {
        return this.generate(null);
    }

    public HallmarkingOrder generate(final Function<HallmarkingOrder.HallmarkingOrderBuilder, HallmarkingOrder.HallmarkingOrderBuilder> decorator) {
        final var order = new HallmarkingOrder(
                UUID.randomUUID(), "order-".concat(UUID.randomUUID().toString()),
                ControlOffice.ZEMK, "100310", null,
                List.of(hallmarkingPositionGenerator.generate()), HallmarkingMethod.LASER,
                HallmarkingLocation.CLIENT,
                true, true, true, OrderStatus.SENT
        );
        if (decorator != null) {
            return decorator.apply(order.toBuilder()).build();
        }
        return order;
    }
}
