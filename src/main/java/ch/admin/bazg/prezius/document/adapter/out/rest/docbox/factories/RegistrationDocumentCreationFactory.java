package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.DocucomSourceEnvironmentEnum;
import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.exceptions.DocumentException;
import ch.admin.bazg.prezius.document.external.docucom.DocucomType;
import ch.admin.bazg.prezius.document.external.docucom.DocumentType;
import ch.admin.bazg.prezius.document.external.docucom.LanguageList;
import ch.admin.bazg.prezius.document.external.docucom.PreziusType;
import ch.admin.bazg.prezius.document.external.docucom.RecipientType;
import ch.admin.bazg.prezius.document.external.docucom.TopicsType;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.List;
import java.util.Locale;

public class RegistrationDocumentCreationFactory extends AbstractDocumentCreationFactory {

    private final Registration registration;
    private final ApplicationType applicationType;
    private final BusinessPartner businessPartner;
    private final byte[] registrationImageAsBase64Bytes;
    private final Locale locale;
    private final DocucomSourceEnvironmentEnum sourceEnvironment;
    private final ResourceBundleMessageSource messageSource;

    public RegistrationDocumentCreationFactory(final Registration registration, final ApplicationType applicationType,
                                               final BusinessPartner businessPartner, byte[] registrationImageAsBase64Bytes, final Locale locale, final DocucomSourceEnvironmentEnum sourceEnvironment) {
        if (!List.of(Locale.ENGLISH, Locale.GERMAN, Locale.FRENCH, Locale.ITALIAN).contains(locale)) {
            throw new IllegalArgumentException("Unsupported locale: %s".formatted(locale));
        }
        this.registration = registration;
        this.applicationType = applicationType;
        this.businessPartner = businessPartner;
        this.registrationImageAsBase64Bytes = registrationImageAsBase64Bytes;
        this.locale = locale;
        this.sourceEnvironment = sourceEnvironment;
        this.messageSource = new ResourceBundleMessageSource();
        this.messageSource.setBasename("lang/messages");
    }

    @Override
    public PreziusDocumentTypeEnum getDocTypeId() {
        return PreziusDocumentTypeEnum.IPMBB;
    }

    @Override
    public String getSourceId() {
        return registration.getDocumentId(locale);
    }

    @Override
    public String getSourceEnvironment() {
        return sourceEnvironment.name();
    }

    @Override
    public DocucomType createDocucomType() throws DocumentException {
        return buildDocucomType(buildMetadataType(), buildDocumentType());
    }

    @Override
    protected TopicsType buildTopicsType() {
        final TopicsType topicsType = new TopicsType();
        topicsType.setPrezius(buildPreziusType());
        return topicsType;
    }

    private PreziusType buildPreziusType() {
        final PreziusType preziusType = new PreziusType();
        preziusType.setRegistration(buildRegistrationType(registration, businessPartner, applicationType, locale, registrationImageAsBase64Bytes, messageSource));
        return preziusType;
    }

    private DocumentType buildDocumentType() throws DocumentException {
        final DocumentType documentType = new DocumentType();
        documentType.setDate(getCreationDate());
        documentType.setDocType(getDocTypeId().name());
        documentType.setLanguage(buildLanguageList());
        documentType.setCicd(buildCicdType());
        documentType.setRecipient(buildRecipientType());
        documentType.setSender(buildSenderType());
        documentType.setLocation("Bern");
        return documentType;
    }

    private RecipientType buildRecipientType() throws DocumentException {
        final RecipientType recipientType = new RecipientType();
        recipientType.setFirstname("");
        recipientType.setLastname("");
        recipientType.setCountryCode("");
        recipientType.setAddressId("");
        return recipientType;
    }

    private LanguageList buildLanguageList() {
        return LanguageList.fromValue(locale.getLanguage());
    }
}
