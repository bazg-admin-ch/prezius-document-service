package ch.admin.bazg.prezius.document.application.services;

import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetImageFromShabPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetRegistrationPort;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RegistrationDocumentDataProvider {

    private final GetImageFromShabPort getImageFromShabPort;
    private final GetRegistrationPort getRegistrationPort;
    private final GetBusinessPartnerPort getBusinessPartnerPort;

    public RegistrationDocumentData getById(final String registrationId) {
        final Registration registration = getRegistrationPort.getById(registrationId);
        final Optional<String> registrationImageUrl = Optional.ofNullable(registration.registrationImageUrl());
        final byte[] registrationImage = registrationImageUrl.map(imageUrl -> imageUrl.contains("shab.ch")
                ? getImageFromShabPort.downloadImageAsBase64Bytes(imageUrl)
                : getRegistrationPort.downloadImage(imageUrl)).orElse(null);

        final String businessPartnerId = registration.businessPartnerId();
        final Optional<BusinessPartner> businessPartner = businessPartnerId != null
                ? getBusinessPartnerPort.getById(businessPartnerId)
                : Optional.empty();

        return new RegistrationDocumentData(
                registration,
                businessPartner,
                businessPartner.orElseGet(() -> extractLegacyOwnerBusinessPartner(registration)),
                registrationImage
        );
    }

    private BusinessPartner extractLegacyOwnerBusinessPartner(final Registration registration) {
        return BusinessPartner.builder()
                              .id(null)
                              .businessPartnerType(BusinessPartner.BusinessPartnerType.COMPANY)
                              .company(BusinessPartner.Company.builder()
                                                              .name(registration.businessPartnerName())
                                                              .build())
                              .address(BusinessPartner.Address.builder()
                                                              .street(registration.businessPartnerStreet())
                                                              .zipCode(registration.businessPartnerZipCode())
                                                              .city(registration.businessPartnerCity())
                                                              .build())
                              .build();
    }

    public record RegistrationDocumentData(
            Registration registration,
            Optional<BusinessPartner> businessPartner,
            BusinessPartner registrationDocumentBusinessPartner,
            byte[] registrationImageAsBase64Bytes
    ) {
        @Override
        public boolean equals(final Object object) {
            if (this == object) {
                return true;
            }
            if (!(object instanceof RegistrationDocumentData that)) {
                return false;
            }
            return Objects.equals(registration, that.registration)
                    && Objects.equals(businessPartner, that.businessPartner)
                    && Objects.equals(registrationDocumentBusinessPartner, that.registrationDocumentBusinessPartner)
                    && Arrays.equals(registrationImageAsBase64Bytes, that.registrationImageAsBase64Bytes);
        }

        @Override
        public int hashCode() {
            return Objects.hash(
                    registration,
                    businessPartner,
                    registrationDocumentBusinessPartner,
                    Arrays.hashCode(registrationImageAsBase64Bytes)
            );
        }

        @Override
        public String toString() {
            return "RegistrationDocumentData[registration=" + registration
                    + ", businessPartner=" + businessPartner
                    + ", registrationDocumentBusinessPartner=" + registrationDocumentBusinessPartner
                    + ", registrationImageAsBase64Bytes=" + Arrays.toString(registrationImageAsBase64Bytes)
                    + ']';
        }
    }
}
