package ch.admin.bazg.prezius.document.application.ports.out;

import ch.admin.bazg.prezius.document.domain.valueobject.Registration;

public interface SendNotificationPort {

    void sendRegistrationDocumentAvailableNotification(
            Registration registration,
            String documentName,
            String documentId,
            String documentLink
    );
}
