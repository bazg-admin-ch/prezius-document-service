package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PreziusDocumentConstants {

    public static final String TENANT_SYSTEM = "prezius";
    public static final String CLIENT = "BAZG";
    public static final String OUTPUT_CHANNEL = "central";
    public static final String DISPATCH_TYPE = "A+";
    public static final Short RETENTION_TIME_IN_MONTH_META_TEN_YEARS = 120;
    public static final Short RETENTION_TIME_IN_MONTH_META_FIVE_YEARS = 60;
}
