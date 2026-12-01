package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.order;


import ch.admin.bazg.prezius.common.domain.hallmark.HallmarkingMethod;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.Invoicing;
import ch.admin.bazg.prezius.common.domain.order.RiskProfile;
import ch.admin.bazg.prezius.common.domain.order.hallmarking.HallmarkingLocation;
import ch.admin.bazg.prezius.common.dto.HallmarkingOrderPublicRestDto;
import ch.admin.bazg.prezius.common.dto.HallmarkingPositionPublicRestDto;
import ch.admin.bazg.prezius.common.publicEnum.OrderStatus;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingPosition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ActiveProfiles("test")
@SpringBootTest(classes = {HallmarkingOrderPublicRestDtoMapperImpl.class})
class HallmarkingOrderPublicRestDtoMapperTest {

    @Autowired
    private HallmarkingOrderPublicRestDtoMapper mapperUnderTest;
    @MockitoBean
    private HallmarkingPositionPublicRestDtoMapper positionPublicRestDtoMapper;


    @Test
    void toModel_whenInputPresent_thenMapToModel() {
        final HallmarkingPositionPublicRestDto hallmarkingPositionPublicRestDto = mock();
        final HallmarkingPosition hallmarkingPosition = mock();

        final var hallmarkingOrderPublicRestDto = new HallmarkingOrderPublicRestDto(
                UUID.randomUUID(), "order_123", ControlOffice.NOIC,
                "business-partner", "intermediary", true,
                true, true, HallmarkingMethod.LASER,
                HallmarkingLocation.OFFICE, Invoicing.CLIENT_ACCOUNT, OrderStatus.SENT,
                LocalDateTime.now(), List.of(hallmarkingPositionPublicRestDto), RiskProfile.LOW,
                true
        );

        when(positionPublicRestDtoMapper.toModel(hallmarkingPositionPublicRestDto)).thenReturn(hallmarkingPosition);
        final HallmarkingOrder mapped = mapperUnderTest.toModel(hallmarkingOrderPublicRestDto);

        assertThat(mapped.orderBusinessId()).isEqualTo(hallmarkingOrderPublicRestDto.orderBusinessId());
        assertThat(mapped.id()).isEqualTo(hallmarkingOrderPublicRestDto.id());
        assertThat(mapped.office().getName()).isEqualTo(hallmarkingOrderPublicRestDto.office().getName());
        assertThat(mapped.businessPartnerId()).isEqualTo(hallmarkingOrderPublicRestDto.businessPartnerId());
        assertThat(mapped.intermediaryBusinessPartnerId()).isEqualTo(hallmarkingOrderPublicRestDto.intermediaryBusinessPartnerId());
        assertThat(mapped.certifiedMaterial()).isEqualTo(hallmarkingOrderPublicRestDto.certifiedMaterial());
        assertThat(mapped.swissPunching()).isEqualTo(hallmarkingOrderPublicRestDto.swissPunching());
        assertThat(mapped.internationalPunching()).isEqualTo(hallmarkingOrderPublicRestDto.internationalPunching());
        assertThat(mapped.hallmarkingMethod()).isEqualTo(hallmarkingOrderPublicRestDto.hallmarkingMethod());
        assertThat(mapped.hallmarkingLocation()).isEqualTo(hallmarkingOrderPublicRestDto.hallmarkingLocation());
        assertThat(mapped.status()).isEqualTo(hallmarkingOrderPublicRestDto.status());
        assertThat(mapped.positions()).isEqualTo(List.of(hallmarkingPosition));
    }
}
