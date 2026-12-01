package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.exceptions.DocumentException;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.external.docucom.PreziusType;
import ch.admin.bazg.prezius.document.external.docucom.TopicsType;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class CertificateDocumentCreationFactory extends AbstractDocumentCreationFactory {

    private static final List<Locale> SUPPORTED_LANGUAGES = List.of(Locale.ENGLISH, Locale.GERMAN, Locale.FRENCH, Locale.ITALIAN);

    private final Registration registration;
    private final BusinessPartner businessPartner;
    private final ApplicationType applicationType;
    private final byte[] registrationImageAsBase64Bytes;
    private final Locale locale;
    private final String sourceId;
    private final DocucomSourceEnvironmentEnum sourceEnvironment;
    private final ResourceBundleMessageSource messageSource;

    public CertificateDocumentCreationFactory(
            final Registration registration,
            final BusinessPartner businessPartner,
            final ApplicationType applicationType,
            final byte[] registrationImageAsBase64Bytes,
            final Locale locale,
            final String sourceId,
            final DocucomSourceEnvironmentEnum sourceEnvironment
    ) {
        if (!SUPPORTED_LANGUAGES.contains(locale)) {
            throw new IllegalArgumentException("Unsupported locale: %s".formatted(locale));
        }
        this.registration = registration;
        this.businessPartner = businessPartner;
        this.applicationType = applicationType;
        this.registrationImageAsBase64Bytes = registrationImageAsBase64Bytes;
        this.locale = locale;
        this.sourceId = sourceId;
        this.sourceEnvironment = sourceEnvironment;
        this.messageSource = new ResourceBundleMessageSource();
        this.messageSource.setDefaultEncoding("UTF-8");
        this.messageSource.setBasename("lang/messages");
    }

    @Override
    public PreziusDocumentTypeEnum getDocTypeId() {
        return PreziusDocumentTypeEnum.MBBLB;
    }

    @Override
    public String getSourceId() {
        return sourceId;
    }

    @Override
    public String getSourceEnvironment() {
        return sourceEnvironment.name();
    }

    @Override
    public DocucomType createDocucomType() throws DocumentException {
        return buildDocucomType(buildMetadataType(), buildDocumentType(businessPartner, locale.getLanguage().toUpperCase(Locale.ROOT)));
    }

    @Override
    protected TopicsType buildTopicsType() {
        final TopicsType topicsType = new TopicsType();
        final PreziusType preziusType = new PreziusType();
        preziusType.setRegistration(buildRegistrationType(registration, businessPartner, applicationType, locale, registrationImageAsBase64Bytes, messageSource));
        topicsType.setPrezius(preziusType);
        return topicsType;
    }
}
