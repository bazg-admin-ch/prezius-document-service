package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;

import java.util.Optional;

public interface GetBusinessPartnerPort {
    Optional<BusinessPartner> getById(String id);
}
