package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.BusinessPartnerReference;
import ch.admin.bazg.prezius.PreziusFileUploadedEvent;
import ch.admin.bazg.prezius.PreziusFileUploadedEventPayload;
import ch.admin.bazg.prezius.document.application.ports.in.usecase.PublishFileForBusinessPartnerUseCase;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
class PreziusFileUploadedEventAdapter {

    private final PublishFileForBusinessPartnerUseCase publishFileForBusinessPartnerUseCase;
    private final DocumentTypeMapper documentTypeMapper;
    private final DocumentSourceMapper documentSourceMapper;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusFileUploadedEvent event) {
        log.info("Processing PreziusFileUploadedEventProcessor: {}.", event.getIdentity().getId());
        final PreziusFileUploadedEventPayload payload = event.getPayload();
        final var mappedDocumentType = documentTypeMapper.toValueObject(payload.getDocumentType());
        final var fileId = event.getReferences().getFileUploadedReference().getFileId();
        final var correlationId = payload.getCorrelationId();

        if (mappedDocumentType == null) {
            log.info("Ignoring PreziusFileUploadedEvent with unsupported document type: {}", payload.getDocumentType());
            return;
        }

        final var documentSource = documentSourceMapper.toValueObject(payload.getDocumentSource());
        final var businessPartnerId = event.getReferences().getOptionalBusinessPartnerReference()
                                           .map(BusinessPartnerReference::getBusinessPartnerId)
                                           .orElse(null);
        publishFileForBusinessPartnerUseCase.process(new PublishFileForBusinessPartnerUseCase.Input(
                correlationId,
                fileId,
                event.getReferences().getDocumentReference().getDocumentId(),
                event.getReferences().getFileUploadedReference().getFileName(),
                mappedDocumentType,
                documentSource,
                payload.getPublishForBusinessPartner(),
                businessPartnerId
        ));
    }
}
