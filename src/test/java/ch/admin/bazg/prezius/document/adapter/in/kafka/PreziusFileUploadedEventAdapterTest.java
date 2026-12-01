package ch.admin.bazg.prezius.document.adapter.in.kafka;

import ch.admin.bazg.prezius.BusinessPartnerReference;
import ch.admin.bazg.prezius.PreziusFileUploadedEvent;
import ch.admin.bazg.prezius.document.application.ports.in.usecase.PublishFileForBusinessPartnerUseCase;
import ch.admin.bazg.prezius.document.generators.event.PreziusFileUploadedEventGenerator;
import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PreziusFileUploadedEventAdapterTest {

    @BeforeAll
    static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }

    private final PreziusFileUploadedEventGenerator generator = new PreziusFileUploadedEventGenerator();

    @Mock
    private PublishFileForBusinessPartnerUseCase publishFileForBusinessPartnerUseCase;
    private final DocumentTypeMapper documentTypeMapper = Mappers.getMapper(DocumentTypeMapper.class);
    private final DocumentSourceMapper documentSourceMapper = Mappers.getMapper(DocumentSourceMapper.class);

    @Test
    void process_whenReceiveEventWithPositionId_thenCallSetPositionAnalysisDoneUseCase() {
        final var adapterUnderTest = new PreziusFileUploadedEventAdapter(
                publishFileForBusinessPartnerUseCase,
                documentTypeMapper,
                documentSourceMapper
        );

        final PreziusFileUploadedEvent event = this.generator.generate();
        event.getPayload().setDocumentType("TEST_REPORT");
        event.getPayload().setDocumentSource("REGISTRATION");
        event.getPayload().setPublishForBusinessPartner(true);
        adapterUnderTest.process(event);

        final var inputCaptor = ArgumentCaptor.forClass(PublishFileForBusinessPartnerUseCase.Input.class);
        verify(publishFileForBusinessPartnerUseCase).process(inputCaptor.capture());
        assertThat(inputCaptor.getValue().correlationId()).isEqualTo(event.getPayload().getCorrelationId());
        assertThat(inputCaptor.getValue().fileId()).isEqualTo(event.getReferences().getFileUploadedReference().getFileId());
        assertThat(inputCaptor.getValue().documentId()).isEqualTo(event.getReferences().getDocumentReference().getDocumentId());
        assertThat(inputCaptor.getValue().fileName()).isEqualTo(event.getReferences().getFileUploadedReference().getFileName());
        assertThat(inputCaptor.getValue().documentType()).isEqualTo(ch.admin.bazg.prezius.common.domain.documents.DocumentType.TEST_REPORT);
        assertThat(inputCaptor.getValue().documentSource()).isEqualTo(ch.admin.bazg.prezius.common.domain.documents.DocumentSource.REGISTRATION);
        assertThat(inputCaptor.getValue().publishForBusinessPartner()).isTrue();
    }

    @Test
    void process_whenReceiveEventWithNullDocumentType_thenIgnoreEvent() {
        final var adapterUnderTest = new PreziusFileUploadedEventAdapter(
                publishFileForBusinessPartnerUseCase,
                documentTypeMapper,
                documentSourceMapper
        );

        final PreziusFileUploadedEvent event = this.generator.generate();
        event.getPayload().setDocumentType(null);

        adapterUnderTest.process(event);

        verify(publishFileForBusinessPartnerUseCase, never()).process(any(PublishFileForBusinessPartnerUseCase.Input.class));
    }

    @Test
    void process_whenReceiveEventWithUnsupportedDocumentType_thenThrowException() {
        final var adapterUnderTest = new PreziusFileUploadedEventAdapter(
                publishFileForBusinessPartnerUseCase,
                documentTypeMapper,
                documentSourceMapper
        );

        final PreziusFileUploadedEvent event = this.generator.generate();
        event.getPayload().setDocumentType("UNSUPPORTED");

        assertThatThrownBy(() -> adapterUnderTest.process(event))
                .isInstanceOf(IllegalArgumentException.class);

        verify(publishFileForBusinessPartnerUseCase, never()).process(any(PublishFileForBusinessPartnerUseCase.Input.class));
    }

    @Test
    void givenUnknownDocumentSource_whenProcess_thenThrowException() {
        final var adapterUnderTest = new PreziusFileUploadedEventAdapter(
                publishFileForBusinessPartnerUseCase,
                documentTypeMapper,
                documentSourceMapper
        );

        final PreziusFileUploadedEvent event = this.generator.generate();
        event.getPayload().setDocumentType("ADDITIONAL_REGISTRATION_DOCUMENTS");
        event.getPayload().setDocumentSource("UNKNOWN");
        event.getPayload().setPublishForBusinessPartner(true);

        assertThatThrownBy(() -> adapterUnderTest.process(event))
                .isInstanceOf(IllegalArgumentException.class);

        verify(publishFileForBusinessPartnerUseCase, never()).process(any(PublishFileForBusinessPartnerUseCase.Input.class));
    }

    @Test
    void givenBusinessPartnerReference_whenProcess_thenPassBusinessPartnerId() {
        final var adapterUnderTest = new PreziusFileUploadedEventAdapter(
                publishFileForBusinessPartnerUseCase,
                documentTypeMapper,
                documentSourceMapper
        );

        final PreziusFileUploadedEvent event = this.generator.generate();
        event.getPayload().setDocumentType("AUDIT_REPORT");
        event.getPayload().setDocumentSource("AUDIT_CASE");
        event.getPayload().setPublishForBusinessPartner(true);
        event.getReferences().setBusinessPartnerReference(new BusinessPartnerReference("BusinessPartner", "businessPartnerId"));

        adapterUnderTest.process(event);

        final var inputCaptor = ArgumentCaptor.forClass(PublishFileForBusinessPartnerUseCase.Input.class);
        verify(publishFileForBusinessPartnerUseCase).process(inputCaptor.capture());
        assertThat(inputCaptor.getValue().businessPartnerId()).isEqualTo("businessPartnerId");
    }

    @Test
    void givenNoBusinessPartnerReference_whenProcess_thenPassNullBusinessPartnerId() {
        final var adapterUnderTest = new PreziusFileUploadedEventAdapter(
                publishFileForBusinessPartnerUseCase,
                documentTypeMapper,
                documentSourceMapper
        );

        final PreziusFileUploadedEvent event = this.generator.generate();
        event.getPayload().setDocumentType("AUDIT_REPORT");
        event.getPayload().setDocumentSource("AUDIT_CASE");
        event.getPayload().setPublishForBusinessPartner(true);
        event.getReferences().setBusinessPartnerReference(null);

        adapterUnderTest.process(event);

        final var inputCaptor = ArgumentCaptor.forClass(PublishFileForBusinessPartnerUseCase.Input.class);
        verify(publishFileForBusinessPartnerUseCase).process(inputCaptor.capture());
        assertThat(inputCaptor.getValue().businessPartnerId()).isNull();
    }

    @Test
    void givenBusinessPartnerReferenceWithoutId_whenProcess_thenPassNullBusinessPartnerId() {
        final var adapterUnderTest = new PreziusFileUploadedEventAdapter(
                publishFileForBusinessPartnerUseCase,
                documentTypeMapper,
                documentSourceMapper
        );

        final PreziusFileUploadedEvent event = this.generator.generate();
        event.getPayload().setDocumentType("AUDIT_REPORT");
        event.getPayload().setDocumentSource("AUDIT_CASE");
        event.getPayload().setPublishForBusinessPartner(true);
        event.getReferences().setBusinessPartnerReference(new BusinessPartnerReference("BusinessPartner", null));

        adapterUnderTest.process(event);

        final var inputCaptor = ArgumentCaptor.forClass(PublishFileForBusinessPartnerUseCase.Input.class);
        verify(publishFileForBusinessPartnerUseCase).process(inputCaptor.capture());
        assertThat(inputCaptor.getValue().businessPartnerId()).isNull();
    }
}
