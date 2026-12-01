package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.factories;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.domain.valueobject.ApplicationType;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.exceptions.DocumentException;
import ch.admin.bazg.prezius.document.external.docucom.*;
import lombok.extern.slf4j.Slf4j;
import net.bytebuddy.asm.Advice;
import org.springframework.context.MessageSource;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.Temporal;
import java.util.Locale;
import java.util.function.Supplier;

import static ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants.CLIENT;
import static ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants.DISPATCH_TYPE;
import static ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants.OUTPUT_CHANNEL;
import static ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentConstants.TENANT_SYSTEM;

@Slf4j
public abstract class AbstractDocumentCreationFactory {

    public abstract PreziusDocumentTypeEnum getDocTypeId();

    public abstract String getSourceId();

    public abstract String getSourceEnvironment();

    public abstract DocucomType createDocucomType() throws DocumentException;

    protected abstract TopicsType buildTopicsType();

    protected DocucomType buildDocucomType(final MetadataType metadataType, final DocumentType documentType) {
        final DocucomType docucomType = new DocucomType();

        final OrderType orderType = buildOrderType();
        final TopicsType topicsType = buildTopicsType();
        documentType.setTopics(topicsType);
        orderType.setDocument(documentType);
        docucomType.setMetadata(metadataType);
        docucomType.setOrder(orderType);
        return docucomType;
    }

    protected MetadataType buildMetadataType() {
        final MetadataType metadataType = new MetadataType();
        metadataType.setMessageId("TBD-MessageId");
        metadataType.setSourceId(getSourceId());
        metadataType.setSourceName(TENANT_SYSTEM.toUpperCase());
        metadataType.setSourceEnvironment(getSourceEnvironment());
        metadataType.setCreationDate(getCreationDate());
        metadataType.setClient(CLIENT);

        return metadataType;
    }

    protected XMLGregorianCalendar getCreationDate() throws DocumentException {
        try {
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(LocalDateTime.now().toString());
        } catch (final DatatypeConfigurationException e) {
            log.error("Error creating creation date", e);
            throw new DocumentException("Error creating creation date");
        }
    }

    protected DocumentType buildDocumentType(final BusinessPartner businessPartner, final String language) throws DocumentException {
        final DocumentType documentType = new DocumentType();
        documentType.setDate(getCreationDate());
        documentType.setDocType(getDocTypeId().name());
        documentType.setLanguage(LanguageList.valueOf(language));
        documentType.setCicd(buildCicdType());
        documentType.setRecipient(buildRecipientType(businessPartner));
        documentType.setSender(buildSenderType());
        documentType.setLocation("Bern");
        return documentType;
    }

    protected OrderType buildOrderType() {
        final OrderType orderType = new OrderType();
        orderType.setOutputChannel(OUTPUT_CHANNEL);
        orderType.setDispatchType(DISPATCH_TYPE);
        return orderType;
    }

    protected SenderType buildSenderType() {
        final SenderType senderType = new SenderType();
        //Mandatory values according to schema validation
        senderType.setFirstname("TBD-Firstname");
        senderType.setLastname("TBD-Lastname");
        senderType.setPostalcode("TBD-Postalcode");
        senderType.setCity("TBD-City");
        senderType.setMainDepartement("TBD-MainDepartement");
        senderType.setDepartement("TBD-Departement");
        return senderType;
    }

    protected RecipientType buildRecipientType(final BusinessPartner businessPartner) throws DocumentException {
        final String bpName = getOrDefaultToEmptyString(() -> getBusinessPartnerName(businessPartner));

        final RecipientType recipientType = new RecipientType();
        recipientType.setName(bpName);
        recipientType.setStreet(getOrDefaultToEmptyString(() -> businessPartner.address().street()));
        recipientType.setStreetNr(getOrDefaultToEmptyString(() -> businessPartner.address().number()));
        recipientType.setCity(getOrDefaultToEmptyString(() -> businessPartner.address().city()));
        recipientType.setPostalcode(getOrDefaultToEmptyString(() -> businessPartner.address().zipCode()));
        recipientType.setCountry(getOrDefaultToEmptyString(() -> businessPartner.address().country()));
        recipientType.setFirstname(getOrDefaultToEmptyString(() -> businessPartner.person().firstName()));
        recipientType.setLastname(getOrDefaultToEmptyString(() -> businessPartner.person().lastName()));
        recipientType.setEmail(businessPartner.email());
        recipientType.setPhoneNumber(getOrDefaultToEmptyString(businessPartner::phoneNumber));

        //Mandatory values according schema validation
        recipientType.setCountryCode("");
        recipientType.setAddressId("");
        recipientType.setGender("M");
        recipientType.setSymbol("");
        recipientType.setDateOfMessage(getXmlDate(Instant.now()));
        recipientType.setOrganisation("");
        recipientType.setOrganisationLine1("");
        recipientType.setOrganisationLine2("");
        recipientType.setOrganisationLine3("");
        recipientType.setCoName("");
        recipientType.setStreetSuffix("");
        recipientType.setAddressline1("");
        recipientType.setAddressline2("");
        recipientType.setAddressline3("");
        recipientType.setAddressline4("");
        recipientType.setAddressline5("");
        recipientType.setAddressline6("");
        recipientType.setAddressline7("");
        recipientType.setAddressline8("");
        recipientType.setPostboxNr("");
        recipientType.setPostboxCity("");
        recipientType.setPostboxPostalcode("");
        recipientType.setRegion("");

        return recipientType;
    }

    protected RegistrationType buildRegistrationType(final Registration registration,
                                                     final BusinessPartner businessPartner,
                                                     final ApplicationType applicationType,
                                                     final Locale locale,
                                                     final byte[] registrationImageAsBase64Bytes,
                                                     final MessageSource messageSource) {
        final var registrationType = new RegistrationType();
        registrationType.setBusinessId(registration.businessId());
        registrationType.setBusinessPartnerName(getOrDefaultToEmptyString(() -> getBusinessPartnerName(businessPartner)));
        registrationType.setBusinessPartnerAddressStreet(getOrDefaultToEmptyString(() -> businessPartner.address().street()));
        registrationType.setBusinessPartnerAddressNumber(getOrDefaultToEmptyString(() -> businessPartner.address().number()));
        registrationType.setBusinessPartnerAddressZipCode(getOrDefaultToEmptyString(() -> businessPartner.address().zipCode()));
        registrationType.setBusinessPartnerAddressCity(getOrDefaultToEmptyString(() -> businessPartner.address().city()));
        registrationType.setRegisteredOn(registration.registeredOn() != null ? registration.registeredOn().toString() : "");
        registrationType.setRenewalOn(registration.lastRenewalOn() != null ? registration.lastRenewalOn().toString() : "");
        registrationType.setChangeOn(registration.modifiedAt() != null ? registration.modifiedAt().toString() : "");
        registrationType.setSolutionOn(registration.deletedOn() != null ? registration.deletedOn().toString() : "");
        registrationType.setExpiryOn(registration.expiresOn() != null ? registration.expiresOn().toString() : "");
        registrationType.setStatus(messageSource.getMessage("registration.status-label.%s".formatted(registration.status()), null, locale));
        final String certification = buildCertificationLabel(applicationType, locale, messageSource);
        registrationType.setCertification(certification != null ? certification : "");
        final String approval = buildRegistrationTypeLabel(registration, locale, messageSource);
        registrationType.setApproval(approval != null ? approval : "");
        final String additionalInfo = buildAdditionalInfoLabel(applicationType, registration, locale, messageSource);
        registrationType.setAdditionalinfo(additionalInfo != null ? additionalInfo : "");
        registrationType.setRegistrationImageBase64(registrationImageAsBase64Bytes);
        registrationType.setLinkRegistration(registration.registrationUrl());
        return registrationType;
    }

    private String buildCertificationLabel(final ApplicationType applicationType, final Locale locale, final MessageSource messageSource) {
        if (applicationType == null) {
            return null;
        }
        return messageSource.getMessage(
                "registration.certification.%s".formatted(applicationType.name()),
                null,
                applicationType.name(),
                locale
        );
    }

    private String buildRegistrationTypeLabel(final Registration registration, final Locale locale, final MessageSource messageSource) {
        if (registration.detailType() == null) {
            return null;
        }
        final String key = registration.detailType() instanceof Enum<?> enumValue ? enumValue.name() : registration.detailType().getName();
        return messageSource.getMessage(
                "registration.registrationType.%s".formatted(key),
                null,
                key,
                locale
        );
    }

    private String buildAdditionalInfoLabel(final ApplicationType applicationType, final Registration registration, final Locale locale, final MessageSource messageSource) {
        if (registration.detailType() == null || applicationType == null) {
            return null;
        }
        final String registrationDetailType = registration.detailType() instanceof Enum<?> enumValue ? enumValue.name() : registration.detailType().getName();
        return messageSource.getMessage(
                "registration.additionalinfo.%s.%s".formatted(applicationType, registrationDetailType),
                null,
                "",
                locale
        );
    }

    protected CicdType buildCicdType() {
        final CicdType cicdType = new CicdType();
        cicdType.setDepartement("TBD-Departement");
        cicdType.setOffice("TBD-Office");
        cicdType.setSection("TBD-Section");
        return cicdType;
    }

    protected static XMLGregorianCalendar getXmlDate(final Temporal localDateTime) throws DocumentException {
        try {
            return DatatypeFactory.newInstance().newXMLGregorianCalendar(localDateTime.toString());
        } catch (final DatatypeConfigurationException e) {
            throw new DocumentException("Error creating XMLGregorianCalendar");
        }
    }

    protected String getOrDefaultToEmptyString(final Supplier<String> resolver) {
        try {
            final var value = resolver.get();
            return value == null ? "" : value;
        } catch (final NullPointerException ex) {
            return "";
        }
    }

    protected String getBusinessPartnerName(final BusinessPartner bp) {
        if (bp.businessPartnerType().equals(BusinessPartner.BusinessPartnerType.PERSON) && bp.person() != null) {
            final String firstName = bp.person().firstName() != null ? bp.person().firstName() : "";
            final String lastName = bp.person().lastName() != null ? bp.person().lastName() : "";
            return (firstName + " " + lastName).trim();
        } else if (bp.businessPartnerType().equals(BusinessPartner.BusinessPartnerType.COMPANY) && bp.company() != null) {
            return bp.company().name() != null ? bp.company().name() : "";
        }
        return "";
    }
}
