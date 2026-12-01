package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingBilling;

import java.util.UUID;

public interface GetHallmarkingBillingPort {
    HallmarkingBilling getHallmarkingBilling(UUID orderId);
}
