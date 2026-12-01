package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.document.domain.valueobject.HallmarkingOrder;

import java.util.UUID;

public interface GetHallmarkingOrdersPort {

    HallmarkingOrder getOrderById(UUID orderId);
}