package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.document.generators.event.PreziusBatchCreatedEventGenerator;
import ch.admin.bazg.prezius.document.services.DocumentService;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusBatchCreatedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final PreziusBatchCreatedEventGenerator generator = new PreziusBatchCreatedEventGenerator();

    @Mock
    private DocumentService documentService;

    @InjectMocks
    private PreziusBatchCreatedEventAdapter processorUnderTest;

    @Test
    void whenProcessPreziusBatchCreatedEvent_thenUpdatePreziusIdentificationDocument() {
        final PreziusBatchCreatedEvent event = this.generator.generate();

        processorUnderTest.process(event);

        verify(documentService).updatePreziusIdentificationDocument(any(), any());
    }

}
