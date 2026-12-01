package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.PreziusPositionAnalysisDoneEvent;
import ch.admin.bazg.prezius.document.application.ports.in.usecase.PublishTestReportDocumentUseCase;
import ch.admin.bazg.prezius.document.generators.event.PreziusPositionAnalysisDoneEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusPositionAnalysisDoneEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final PreziusPositionAnalysisDoneEventGenerator generator = new PreziusPositionAnalysisDoneEventGenerator();

    @Mock
    private PublishTestReportDocumentUseCase publishTestReportDocumentUseCase;

    @InjectMocks
    private PreziusPositionAnalysisDoneEventAdapter adapterUnderTest;

    @Test
    void process_whenReceiveEventWithPositionId_thenCallUseCaseWithPositinoId() {
        final var positionId = UUID.randomUUID();
        final PreziusPositionAnalysisDoneEvent event = this.generator.generate();
        event.getReferences().getPositionReference().setPositionId(positionId.toString());

        adapterUnderTest.process(event);

        verify(publishTestReportDocumentUseCase).process(positionId);
    }
}