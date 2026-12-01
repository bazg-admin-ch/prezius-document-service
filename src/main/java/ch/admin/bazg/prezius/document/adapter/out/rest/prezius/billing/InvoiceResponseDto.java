package ch.admin.bazg.prezius.document.adapter.out.rest.prezius.billing;

import ch.admin.bazg.prezius.common.domain.order.ControlOffice;

import java.util.UUID;

record InvoiceResponseDto(UUID id,
                          String businessId,
                          String businessPartnerId,
                          String intermediaryBusinessPartnerId,
                          ControlOffice office
) {}
