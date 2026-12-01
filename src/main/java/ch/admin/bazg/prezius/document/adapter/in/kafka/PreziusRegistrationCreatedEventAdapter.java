package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateRegistrationCertificateUseCase;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
class PreziusRegistrationCreatedEventAdapter {

    private final CreateRegistrationCertificateUseCase createRegistrationCertificateUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusRegistrationCreatedEvent event) {
        final String registrationReferenceId = event.getReferences().getRegistrationReference().getRegistrationId();
        final String createdByApplicationId = event.getReferences().getRegistrationReference().getCreatedByApplicationId();
        log.info("Processing PreziusRegistrationCreatedEvent for registrationReferenceId {}.", registrationReferenceId);
        createRegistrationCertificateUseCase.process(registrationReferenceId, createdByApplicationId);
    }
}
