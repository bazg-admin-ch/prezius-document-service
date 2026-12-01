package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order.analysis;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Invoicing;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType;
import ch.admin.bazg.prezius.common.dto.AnalysisOrderPublicRestDto;
import ch.admin.bazg.prezius.common.dto.AnalysisPositionPublicRestDto;
import ch.admin.bazg.prezius.common.publicEnum.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {PublicAnalysisOrderResponseDtoMapperImpl.class})
class PublicAnalysisOrderResponseDtoMapperTest {

    @Autowired
    private PublicAnalysisOrderResponseDtoMapper mapperUnderTest;

    @Test
    void whenPublicAnalysisOrderResponseDtoMapper_thenMapToAnalysisOrder() {
        final var analysisPositionDto = new AnalysisPositionPublicRestDto(
                UUID.randomUUID(), null,
                "order_123", 1, "description",
                false, null
        );
        final var analysisOrderPublicRestDto = new AnalysisOrderPublicRestDto(
                UUID.randomUUID(), "order_123", ControlOffice.BASC,
                "123456", null, Invoicing.SINGLE_BILL,
                OrderStatus.SENT, List.of(analysisPositionDto), AnalysisType.CONFORMITY_EVALUATION,
                null, true, false, false, true, false, "clientReference", LocalDateTime.now(), LocalDateTime.now()
        );

        final var result = mapperUnderTest.toModel(analysisOrderPublicRestDto);

        assertThat(result.id()).isEqualTo(analysisOrderPublicRestDto.id());
        assertThat(result.orderBusinessId()).isEqualTo(analysisOrderPublicRestDto.orderBusinessId());
        assertThat(result.office()).isEqualTo(analysisOrderPublicRestDto.office());
        assertThat(result.clientReference()).isEqualTo(analysisOrderPublicRestDto.clientReference());
        assertThat(result.businessPartnerId()).isEqualTo(analysisOrderPublicRestDto.businessPartnerId());
        assertThat(result.intermediaryBusinessPartnerId()).isEqualTo(analysisOrderPublicRestDto.intermediaryBusinessPartnerId());
        assertThat(result.analysisType()).isEqualTo(analysisOrderPublicRestDto.analysisType());
        assertThat(result.analysisOption()).isEqualTo(analysisOrderPublicRestDto.analysisOption());
        assertThat(result.status()).isEqualTo(analysisOrderPublicRestDto.status());
        assertThat(result.clientReference()).isEqualTo(analysisOrderPublicRestDto.clientReference());
        assertThat(result.ag()).isEqualTo(analysisOrderPublicRestDto.ag());
        assertThat(result.au()).isEqualTo(analysisOrderPublicRestDto.au());
        assertThat(result.pd()).isEqualTo(analysisOrderPublicRestDto.pd());
        assertThat(result.pt()).isEqualTo(analysisOrderPublicRestDto.pt());
        assertThat(result.positions()).hasSize(1);
        assertThat(result.positions().getFirst().id()).isEqualTo(analysisPositionDto.id());
        assertThat(result.positions().getFirst().orderBusinessId()).isEqualTo(analysisPositionDto.orderBusinessId());
        assertThat(result.positions().getFirst().orderId()).isEqualTo(analysisPositionDto.orderId());
        assertThat(result.positions().getFirst().number()).isEqualTo(analysisPositionDto.number());
        assertThat(result.positions().getFirst().description()).isEqualTo(analysisPositionDto.description());
    }
}
