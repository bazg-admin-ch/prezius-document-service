package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusOrderMaterialSentEvent;
import ch.admin.bazg.prezius.common.domain.order.OrderType;
import ch.admin.bazg.prezius.document.services.DocumentService;
import ch.admin.bit.jeap.messaging.idempotence.messagehandler.IdempotentMessageHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class PreziusOrderMaterialSentEventAdapter {

    private final DocumentService documentService;

    @Transactional
    @IdempotentMessageHandler
    public void process(final PreziusOrderMaterialSentEvent event) {
        log.info("Processing PreziusOrderCheckedEvent: {}.", event.getIdentity().getId());

        final UUID orderId = UUID.fromString(event.getReferences().getOrderRef().getOrderId());
        final OrderType type = OrderType.valueOf(event.getReferences().getOrderReference().getType());
        documentService.createPreziusIdentificationDocument(orderId, type);
    }

}
