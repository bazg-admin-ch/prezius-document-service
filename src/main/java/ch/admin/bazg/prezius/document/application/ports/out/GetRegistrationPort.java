package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.document.domain.valueobject.Registration;

public interface GetRegistrationPort {
    Registration getById(String registrationId);
    byte[] downloadImage(String imageUrl);
}
