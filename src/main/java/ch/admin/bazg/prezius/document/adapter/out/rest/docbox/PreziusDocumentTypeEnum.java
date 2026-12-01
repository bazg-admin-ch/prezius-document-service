package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.ArchiveIndexType;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration.dto.ArchiveStrategy;
import lombok.AllArgsConstructor;
import lombok.Getter;

import static ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_FIVE_YEARS;
import static ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants.RETENTION_TIME_IN_MONTH_META_TEN_YEARS;

@AllArgsConstructor
@Getter
public enum PreziusDocumentTypeEnum {
    APKZK("costssummary", "PREZIUS_COSTSSUMMARY", RETENTION_TIME_IN_MONTH_META_TEN_YEARS, ArchiveStrategy.IMMEDIATELY, "PREZIUS_APKZK", ArchiveIndexType.STANDARD),
    APKZB("costssummary", "PREZIUS_COSTSSUMMARY", RETENTION_TIME_IN_MONTH_META_TEN_YEARS, ArchiveStrategy.IMMEDIATELY, "PREZIUS_APKZB", ArchiveIndexType.STANDARD),
    APBGK(Constants.IDENTIFICATION_DOC_TYPE, Constants.IDENTIFICATION_CONFIG_NAME, null, ArchiveStrategy.NONE, null, null),
    APBGB(Constants.IDENTIFICATION_DOC_TYPE, Constants.IDENTIFICATION_CONFIG_NAME, null, ArchiveStrategy.NONE, null, null),
    ANBGK(Constants.IDENTIFICATION_DOC_TYPE, Constants.IDENTIFICATION_ANALYSIS_CONFIG_NAME, null, ArchiveStrategy.NONE, null, null),
    ANBGB(Constants.IDENTIFICATION_DOC_TYPE, Constants.IDENTIFICATION_ANALYSIS_CONFIG_NAME, null, ArchiveStrategy.NONE, null, null),
    PLRGK("invoice", "-", null, ArchiveStrategy.NONE, null, null),
    ANPBB("protocol", "-", null, ArchiveStrategy.NONE, null, null),
    ANPBK("protocol", "-", null, ArchiveStrategy.NONE, null, null),
    IPMBB(Constants.REGISTRATION_DOC_TYPE, "PREZIUS_INFORMATION_AUTHORIZATION", null, ArchiveStrategy.NONE, null, null),
    MBGDB(Constants.REGISTRATION_DOC_TYPE, "-", null, ArchiveStrategy.NONE, null, null),
    MBAAB(Constants.REGISTRATION_DOC_TYPE, "-", null, ArchiveStrategy.NONE, null, null),
    MBBLB(Constants.REGISTRATION_DOC_TYPE, "PREZIUS_INFORMATION_TMARK", RETENTION_TIME_IN_MONTH_META_FIVE_YEARS, ArchiveStrategy.IMMEDIATELY, "PREZIUS_MBBLB", ArchiveIndexType.STANDARD)
    ;

    private final String docType;
    private final String templateConfigName;
    private final Short retentionTimeMeta;
    private final ArchiveStrategy archiveStrategy;
    private final String archiveDocClass;
    private final ArchiveIndexType archiveIndexType;

    private static class Constants {
        private static final String IDENTIFICATION_CONFIG_NAME = "PREZIUS_IDENTIFICATION";
        private static final String IDENTIFICATION_DOC_TYPE = "identificationdocument";
        private static final String IDENTIFICATION_ANALYSIS_CONFIG_NAME = "PREZIUS_IDENTIFICATION_ANALYSIS";
        private static final String REGISTRATION_DOC_TYPE = "registration";
    }
}
