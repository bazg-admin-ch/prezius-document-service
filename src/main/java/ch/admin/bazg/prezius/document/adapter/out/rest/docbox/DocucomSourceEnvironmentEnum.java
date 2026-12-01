package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

/**
 * Possible SourceEnvironment settings according BBL xsd.
 * TEST / INTEGRATION are not used in Dazit.
 */
public enum DocucomSourceEnvironmentEnum {
    LOCAL,
    DEVELOPMENT,
    TEST,
    INTEGRATION,
    REFERENCE,
    ACCEPTANCE,
    PRODUCTION
}
