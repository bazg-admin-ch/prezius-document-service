package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.document.domain.valueobject.Invoice;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(classes = {InvoicePublicRestDtoMapperImpl.class})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class InvoicePublicRestDtoMapperTest {

    private final InvoicePublicRestDtoMapper mapperUnderTest;

    @Test
    void toValueObject_whenPassInvoiceResponseDto_thenMapCorrectToInvoice() {
        final var invoiceResponseDto = new InvoiceResponseDto(UUID.randomUUID(), "businessId", "bpId", "intermediaryBpId", ControlOffice.BASC);
        final Invoice resultedValueObject = mapperUnderTest.toValueObject(invoiceResponseDto);
        assertThat(resultedValueObject.businessId()).isEqualTo(invoiceResponseDto.businessId());
        assertThat(resultedValueObject.businessPartnerId()).isEqualTo(invoiceResponseDto.businessPartnerId());
        assertThat(resultedValueObject.intermediaryBusinessPartnerId()).isEqualTo(invoiceResponseDto.intermediaryBusinessPartnerId());
    }
}
