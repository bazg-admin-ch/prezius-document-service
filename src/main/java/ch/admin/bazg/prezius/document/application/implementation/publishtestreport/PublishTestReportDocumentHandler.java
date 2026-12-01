package ch.admin.bazg.prezius.document.application.implementation.publishtestreport;

import ch.admin.bazg.prezius.common.domain.documents.DocumentType;
import ch.admin.bazg.prezius.document.application.ports.external.GetAnalysisOrderPort;
import ch.admin.bazg.prezius.document.application.ports.in.usecase.PublishTestReportDocumentUseCase;
import ch.admin.bazg.prezius.document.application.ports.out.DownloadDocumentPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetAnalysisPositionsPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetTestReportNumberPort;
import ch.admin.bazg.prezius.document.application.ports.out.UploadDocumentPort;
import ch.admin.bazg.prezius.document.config.FeatureFlags;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisOrder;
import ch.admin.bazg.prezius.document.domain.valueobject.AnalysisPosition;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
@Transactional
@RequiredArgsConstructor
@Slf4j
class PublishTestReportDocumentHandler implements PublishTestReportDocumentUseCase {

    private final GetAnalysisOrderPort getAnalysisOrderPort;
    private final GetAnalysisPositionsPort getAnalysisPositionsPort;
    private final DownloadDocumentPort downloadDocumentPort;
    private final GetBusinessPartnerPort getBusinessPartnerPort;
    private final UploadDocumentPort uploadDocumentPort;
    private final GetTestReportNumberPort getTestReportNumberPort;

    private static final DocumentType TEST_REPORT_TYPE = DocumentType.TEST_REPORT;

    @Override
    @SuppressWarnings("java:S125") //Delete this after MARSCHA-4320
    public void process(final UUID positionId) {
        if (!FeatureFlags.PREZIUS_DFEA_3981_EMK_IMPROVEMENT.isActive()) {
            return;
        }

        final AnalysisPosition analysisPosition = this.getAnalysisPositionsPort.getById(positionId);
        final AnalysisOrder analysisOrder = this.getAnalysisOrderPort.getById(analysisPosition.orderId());

        final byte[] fileContent = getFileContent(positionId);
        final String businessPartnerLanguage = getBusinessPartnerLanguage(analysisOrder.businessPartnerId());
        final String testReportNumber = getTestReportNumberPort.getTestReportNumber(positionId);
        final String testReportNumberAsSourceId = formatTestReportNumberToSourceId(testReportNumber);

        final boolean isInternal = analysisOrder.analysisType().isInternal();

        // workaround for internal orders, because Chartera doesn't accept an empty business partner list, so we use order business id
        final String businessPartnerId = isInternal ? "dummyvalue" : analysisOrder.businessPartnerId();
        final String intermediaryBusinessPartnerId = isInternal ? null : analysisOrder.intermediaryBusinessPartnerId();

        uploadDocumentPort.upload(new UploadDocumentPort.Input(
                TEST_REPORT_TYPE, analysisOrder.office(),
                businessPartnerId, intermediaryBusinessPartnerId,
                testReportNumberAsSourceId, analysisOrder.orderBusinessId(),
                fileContent, businessPartnerLanguage
        ));

        log.info("Test Report document with testReportNumber {} for businessPartner {} uploaded.",
                 testReportNumberAsSourceId, businessPartnerId);

    }

    @SuppressWarnings("java:S1144")
    private String formatTestReportNumberToSourceId(final String originalTestReportNumber) {
        final String formattedTodayDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        return "%s-PMAN-%s".formatted(formattedTodayDate, originalTestReportNumber);
    }

    private String getBusinessPartnerLanguage(final String businessPartnerId) {
        final BusinessPartner businessPartner = getBusinessPartnerPort.getById(businessPartnerId)
                                                                      .orElseThrow(() -> new IllegalStateException("BusinessPartner not found"));
        return businessPartner.correspondenceLanguage() != null ? businessPartner.correspondenceLanguage() : "DE";
    }

    private byte[] getFileContent(final UUID positionId) {
        try {
            return downloadDocumentPort.getLastByDocumentTypeAndId(TEST_REPORT_TYPE, positionId.toString()).getContentAsByteArray();
        } catch (final Exception e) {
            throw new IllegalStateException("Error getting file content from input service", e);
        }
    }
}
