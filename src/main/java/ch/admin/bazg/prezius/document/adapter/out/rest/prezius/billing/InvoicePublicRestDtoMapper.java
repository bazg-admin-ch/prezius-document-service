package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import ch.admin.bazg.prezius.document.domain.valueobject.Invoice;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
interface InvoicePublicRestDtoMapper {
    Invoice toValueObject(InvoiceResponseDto invoiceResponseDto);
}
