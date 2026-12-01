package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateRegistrationCertificateUseCase;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
class PreziusRegistrationUpdatedEventAdapter {

    private final CreateRegistrationCertificateUseCase createRegistrationCertificateUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusRegistrationUpdatedEvent event) {
        final String registrationReferenceId = event.getReferences().getRegistrationReference().getRegistrationId();
        final String updatedByApplicationId = event.getReferences().getRegistrationReference().getUpdatedByApplicationId();
        log.info("Processing PreziusRegistrationUpdatedEvent for registrationReferenceId {}.", registrationReferenceId);
        createRegistrationCertificateUseCase.process(registrationReferenceId, updatedByApplicationId);
    }
}
