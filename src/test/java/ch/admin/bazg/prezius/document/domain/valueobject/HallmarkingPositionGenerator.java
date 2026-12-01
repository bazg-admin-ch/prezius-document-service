package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Function;

@Component
public class HallmarkingPositionGenerator {

    public HallmarkingPosition generate() {
        return this.generate(null);
    }

    public HallmarkingPosition generate(final Function<HallmarkingPosition.HallmarkingPositionBuilder, HallmarkingPosition.HallmarkingPositionBuilder> decorator) {
        final var position = new HallmarkingPosition(
                UUID.randomUUID(), UUID.randomUUID(), "123",
                1, 1, 1, GoodsType.JEWELRY,
                true, true, false, false,
                "clientReference",
                "tool"
        );
        if (decorator != null) {
            return decorator.apply(position.toBuilder()).build();
        }
        return position;
    }
}
