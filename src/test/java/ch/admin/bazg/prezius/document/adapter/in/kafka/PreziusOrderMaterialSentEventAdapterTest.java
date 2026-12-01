package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusOrderMaterialSentEvent;
import ch.admin.bazg.prezius.document.generators.event.PreziusOrderMaterialSentEventGenerator;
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
class PreziusOrderMaterialSentEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final PreziusOrderMaterialSentEventGenerator generator = new PreziusOrderMaterialSentEventGenerator();

    @Mock
    private DocumentService documentService;

    @InjectMocks
    private PreziusOrderMaterialSentEventAdapter processorUnderTest;

    @Test
    void whenProcessPreziusOrderMaterialSentEvent_thenCreatePreziusIdentificationDocument() {
        final PreziusOrderMaterialSentEvent event = this.generator.generate();

        processorUnderTest.process(event);

        verify(documentService).createPreziusIdentificationDocument(any(), any());
    }

}
