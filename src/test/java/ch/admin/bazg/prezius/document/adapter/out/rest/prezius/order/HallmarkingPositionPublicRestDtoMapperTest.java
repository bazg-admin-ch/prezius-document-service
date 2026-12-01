package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order;

import ch.admin.bazg.prezius.common.domain.order.hallmarking.Category;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.GoodsType;
import ch.admin.bazg.prezius.common.dto.HallmarkingPositionPublicRestDto;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingPosition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {HallmarkingPositionPublicRestDtoMapperImpl.class})
class HallmarkingPositionPublicRestDtoMapperTest {

    @Autowired
    private HallmarkingPositionPublicRestDtoMapper mapperUnderTest;

    @Test
    void toModel_whenInputPresent_thenMapToModel() {
        final var hallmarkingPositionPublicRestDto = new HallmarkingPositionPublicRestDto(
                UUID.randomUUID(), UUID.randomUUID(),
                "order-business-id", 1,
                1, 1,
                GoodsType.JEWELRY, true, true,
                true, true,
                "respMark",
                "tool",
                2,
                0, false,
                false, false,
                false, true, true, false,
                new HallmarkingPositionPublicRestDto.AnalysisOrderReferenceDto(UUID.randomUUID(), "analysisOrderId"),
                BigDecimal.TWO, Category.MIX, "fineness", "clientReference"

        );

        final HallmarkingPosition mapped = mapperUnderTest.toModel(hallmarkingPositionPublicRestDto);

        assertThat(mapped.id()).isEqualTo(hallmarkingPositionPublicRestDto.id());
        assertThat(mapped.number()).isEqualTo(hallmarkingPositionPublicRestDto.number());
        assertThat(mapped.batchCount()).isEqualTo(hallmarkingPositionPublicRestDto.batchCount());
        assertThat(mapped.pieceCount()).isEqualTo(hallmarkingPositionPublicRestDto.pieceCount());
        assertThat(mapped.goodsType()).isEqualTo(hallmarkingPositionPublicRestDto.goodsType());
        assertThat(mapped.au()).isEqualTo(hallmarkingPositionPublicRestDto.au());
        assertThat(mapped.ag()).isEqualTo(hallmarkingPositionPublicRestDto.ag());
        assertThat(mapped.pd()).isEqualTo(hallmarkingPositionPublicRestDto.pd());
        assertThat(mapped.pt()).isEqualTo(hallmarkingPositionPublicRestDto.pt());
        assertThat(mapped.clientReference()).isEqualTo(hallmarkingPositionPublicRestDto.clientReference());

    }
}