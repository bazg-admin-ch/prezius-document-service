package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationChangeType;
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
    private final RegistrationChangeType changeType;
    private final LocalDate changeDate;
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
        this(registration, businessPartner, applicationType, registrationImageAsBase64Bytes, locale, sourceId, sourceEnvironment, null, null);
    }

    public CertificateDocumentCreationFactory(
            final Registration registration,
            final BusinessPartner businessPartner,
            final ApplicationType applicationType,
            final byte[] registrationImageAsBase64Bytes,
            final Locale locale,
            final String sourceId,
            final DocucomSourceEnvironmentEnum sourceEnvironment,
            final RegistrationChangeType changeType,
            final LocalDate changeDate
    ) {
        if (!SUPPORTED_LANGUAGES.contains(locale)) {
            throw new IllegalArgumentException("Unsupported locale: %s".formatted(locale));
        }
        this.registration = registration;
        this.businessPartner = businessPartner;
        this.applicationType = applicationType;
        this.changeType = changeType;
        this.changeDate = changeDate;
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
        final var registrationType = buildRegistrationType(registration, businessPartner, applicationType, locale, registrationImageAsBase64Bytes, messageSource);
        if (applicationType == null && changeType == RegistrationChangeType.BUSINESS_PARTNER_CHANGE) {
            registrationType.setCertification(messageSource.getMessage("registration.certification.BUSINESS_PARTNER_CHANGE", null, locale));
            registrationType.setChangeOn(changeDate.toString());
        }
        preziusType.setRegistration(registrationType);
        topicsType.setPrezius(preziusType);
        return topicsType;
    }
}
