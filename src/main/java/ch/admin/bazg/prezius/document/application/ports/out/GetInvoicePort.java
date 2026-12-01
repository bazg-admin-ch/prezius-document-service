package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.document.domain.valueobject.Invoice;

public interface GetInvoicePort {
    Invoice getInvoice(String invoiceId);
}
