package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusPositionAnalysisDoneEvent;
import ch.admin.bazg.prezius.document.application.ports.in.usecase.PublishTestReportDocumentUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class PreziusPositionAnalysisDoneEventAdapter {

    private final PublishTestReportDocumentUseCase publishTestReportDocumentUseCase;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusPositionAnalysisDoneEvent event) {
        log.info("Processing PreziusPositionAnalysisDoneEvent: {}.", event.getIdentity().getId());
        final var positionId = UUID.fromString(event.getReferences().getPositionReference().getPositionId());

        publishTestReportDocumentUseCase.process(positionId);
    }
}
