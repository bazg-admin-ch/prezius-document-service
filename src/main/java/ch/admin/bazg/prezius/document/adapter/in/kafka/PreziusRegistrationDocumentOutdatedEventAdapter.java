package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateRegistrationPdfSummaryDocumentUseCase;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEvent;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
class PreziusRegistrationDocumentOutdatedEventAdapter {

    private final CreateRegistrationPdfSummaryDocumentUseCase createRegistrationPdfSummaryDocumentUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusRegistrationDocumentOutdatedEvent event) {
        final String registrationReferenceId = event.getReferences().getRegistrationReference().getRegistrationId();
        log.info("Processing PreziusRegistrationDocumentOutdatedEvent for registrationReferenceId {}.", registrationReferenceId);
        createRegistrationPdfSummaryDocumentUseCase.process(registrationReferenceId);
    }
}
