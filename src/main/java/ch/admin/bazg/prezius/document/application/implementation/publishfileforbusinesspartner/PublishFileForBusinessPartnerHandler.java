package ch.admin.bazg.prezius.document.application.implementation.publishfileforbusinesspartner;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.common.domain.documents.DocumentSource;
import ch.admin.bazg.prezius.common.domain.order.ControlOffice;
import ch.admin.bazg.prezius.common.domain.order.analysis.AnalysisType;
import ch.admin.bazg.prezius.document.application.ports.external.GetAnalysisOrderPort;
import ch.admin.bazg.prezius.document.application.ports.in.usecase.PublishFileForBusinessPartnerUseCase;
import ch.admin.bazg.prezius.document.application.ports.out.GetCharteraOutputDeeplinkPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetAnalysisPositionsPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.DownloadDocumentPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetInvoicePort;
import ch.admin.bazg.prezius.document.application.ports.out.GetRegistrationPort;
import ch.admin.bazg.prezius.document.application.ports.out.SendNotificationPort;
import ch.admin.bazg.prezius.document.application.ports.out.UploadDocumentPort;
import ch.admin.bazg.prezius.document.config.FeatureFlags;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPosition;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Invoice;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
class PublishFileForBusinessPartnerHandler implements PublishFileForBusinessPartnerUseCase {

    private final GetAnalysisOrderPort getAnalysisOrderPort;
    private final GetAnalysisPositionsPort getAnalysisPositionsPort;
    private final UploadDocumentPort uploadDocumentPort;
    private final DownloadDocumentPort downloadDocumentPort;
    private final GetInvoicePort getInvoicePort;
    private final GetBusinessPartnerPort getBusinessPartnerPort;
    private final GetRegistrationPort getRegistrationPort;
    private final GetCharteraOutputDeeplinkPort getCharteraOutputDeeplinkPort;
    private final SendNotificationPort sendNotificationPort;

    @Override
    public void process(final PublishFileForBusinessPartnerUseCase.Input input) {
        switch (input.documentType()) {
            case INVOICE -> this.createInvoiceDocument(input.correlationId(), input.fileId());
            case TEST_REPORT -> this.createTestReportDocument(input.correlationId(), input.fileId());
            case ADDITIONAL_REGISTRATION_DOCUMENTS -> this.createRegistrationDocument(input);
            case AUDIT_REPORT -> this.createAuditReportDocument(input);
            default -> log.info("Unsupported document type: {}", input.documentType());
        }
    }

    private void createInvoiceDocument(final String correlationId, final String fileId) {
        final Invoice invoice = getInvoicePort.getInvoice(correlationId);
        uploadDocumentPort.upload(new UploadDocumentPort.Input(
                DocumentType.INVOICE, ControlOffice.CDFC,
                invoice.businessPartnerId(), invoice.intermediaryBusinessPartnerId(),
                fileId, invoice.businessId(),
                getFileContent(fileId), "FR"
        ));
        log.info("Invoice document with businessId {} for businessPartner {} and uploaded invoice wih fileId {} was created.",
                 invoice.businessId(), invoice.businessPartnerId(), fileId);
    }

    private void createTestReportDocument(final String correlationId, final String fileId) {
        if (FeatureFlags.PREZIUS_DFEA_3981_EMK_IMPROVEMENT.isActive()) {
            return;
        }
        final AnalysisPosition analysisPosition = this.getAnalysisPositionsPort.getById(UUID.fromString(correlationId));
        final AnalysisOrder analysisOrder = this.getAnalysisOrderPort.getById(analysisPosition.orderId());
        if (analysisOrder.analysisType().name().equals(AnalysisType.SAMPLES_FROM_HALLMARKING.name())) {
            return;
        }
        uploadDocumentPort.upload(new UploadDocumentPort.Input(
                DocumentType.TEST_REPORT, analysisOrder.office(),
                analysisOrder.businessPartnerId(), analysisOrder.intermediaryBusinessPartnerId(),
                correlationId, correlationId,
                getFileContent(fileId), getLanguage(analysisOrder.businessPartnerId())
        ));
        log.info("Test report document for analysis position {} from analysis order {} is created.", analysisPosition.id(), analysisOrder.id());
    }

    private void createRegistrationDocument(final PublishFileForBusinessPartnerUseCase.Input input) {
        if (!input.publishForBusinessPartner() || input.documentSource() != DocumentSource.REGISTRATION) {
            log.info("Skipping registration document {} because it is not marked for business partner publishing.", input.fileId());
            return;
        }

        final Registration registration = getRegistrationPort.getById(input.correlationId());
        final String businessPartnerId = requireValue(registration.businessPartnerId(), "Registration business partner ID");
        final String documentId = requireValue(input.documentId(), "Uploaded document ID");
        final String documentName = requireValue(input.fileName(), "Uploaded document name");
        final byte[] fileContent = getFileContent(input.fileId());

        uploadDocumentPort.upload(new UploadDocumentPort.Input(
                DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS,
                ControlOffice.ZEMK,
                businessPartnerId,
                null,
                input.fileId(),
                registration.businessId(),
                fileContent,
                getLanguage(businessPartnerId)
        ));

        final String documentLink = getCharteraOutputDeeplinkPort.getDocumentDeeplink(
                input.fileId(),
                DocumentType.ADDITIONAL_REGISTRATION_DOCUMENTS.getBazgCode()
        );
        sendNotificationPort.sendRegistrationDocumentAvailableNotification(registration, documentName, documentId, documentLink);

        log.info("Registration document {} for registration {} was published for business partner {}.",
                 documentId, registration.businessId(), businessPartnerId);
    }

    private void createAuditReportDocument(final PublishFileForBusinessPartnerUseCase.Input input) {
        if (!input.publishForBusinessPartner() || input.documentSource() != DocumentSource.AUDIT_CASE) {
            log.info("Skipping audit report document {} because it is not marked for business partner publishing.", input.fileId());
            return;
        }

        final String businessPartnerId = requireValue(input.businessPartnerId(), "Audit business partner ID");
        final byte[] fileContent = getFileContent(input.fileId());

        uploadDocumentPort.upload(new UploadDocumentPort.Input(
                DocumentType.AUDIT_REPORT,
                ControlOffice.ZEMK,
                businessPartnerId,
                null,
                input.fileId(),
                input.correlationId(),
                fileContent,
                getLanguage(businessPartnerId)
        ));

        log.info("Audit report document {} was published for business partner {}.", input.fileId(), businessPartnerId);
    }

    private byte[] getFileContent(final String fileId) {
        try {
            return this.downloadDocumentPort.getById(fileId).getContentAsByteArray();
        } catch (final Exception e) {
            throw new IllegalStateException("Error getting file content from input service", e);
        }
    }

    private String getLanguage(final String businessPartnerId) {
        final BusinessPartner businessPartner = getBusinessPartnerPort.getById(businessPartnerId)
                                                                      .orElseThrow(() -> new IllegalStateException("BusinessPartner not found"));
        return businessPartner.correspondenceLanguage() != null ? businessPartner.correspondenceLanguage() : "DE";
    }

    private String requireValue(final String value, final String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("%s is missing".formatted(fieldName));
        }
        return value;
    }
}
