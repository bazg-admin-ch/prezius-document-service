package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.BillingType;
import ch.admin.bazg.prezius.PreziusBillingCreatedEvent;
import ch.admin.bazg.prezius.document.application.ports.in.usecase.CreateCostSummaryDocumentUseCase;
import ch.admin.bazg.prezius.document.generators.event.PreziusBillingCreatedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusBillingCreatedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final PreziusBillingCreatedEventGenerator generator = new PreziusBillingCreatedEventGenerator();

    @Mock
    private CreateCostSummaryDocumentUseCase createCostSummaryDocumentUseCase;

    @InjectMocks
    private PreziusBillingCreatedEventAdapter processorUnderTest;

    @Test
    void whenProcessPreziusBillingCreatedEvent_thenCreatePreziusCostsSummaryDocument() {
        final PreziusBillingCreatedEvent event = this.generator.generate();
        final UUID billableId = UUID.fromString(event.getReferences().getOrderReference().getBillableId());

        processorUnderTest.process(event);

        verify(createCostSummaryDocumentUseCase).process(billableId, CreateCostSummaryDocumentUseCase.BillingType.HALLMARKING_ORDER);
    }

    @ParameterizedTest
    @EnumSource(BillingType.class)
    void whenProcessPreziusBillingCreatedEvent_thenAllBillingTypesAreConsumedCorrectly(final BillingType billingType) {
        final PreziusBillingCreatedEvent event = this.generator.generate(billingType);
        final UUID billableId = UUID.fromString(event.getReferences().getOrderReference().getBillableId());

        processorUnderTest.process(event);

        verify(createCostSummaryDocumentUseCase).process(billableId, CreateCostSummaryDocumentUseCase.BillingType.valueOf(billingType.name()));
    }

}
