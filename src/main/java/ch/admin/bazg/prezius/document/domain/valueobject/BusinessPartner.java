package ch.admin.bazg.prezius.document.domain.valueobject;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import javax.annotation.Nullable;
import java.util.List;

@Builder(toBuilder = true)
public record BusinessPartner(
        String id,
        BusinessPartnerType businessPartnerType,
        @Nullable
        Person person,
        @Nullable
        Company company,
        Address address,
        @Nullable
        String phoneNumber,
        @Nullable
        String phoneNumberCountryCode,
        @Nullable
        String email,
        @Nullable
        String correspondenceLanguage,
        @Nullable
        String taxNumber,
        @Nullable
        String segmentation,
        @Nullable
        Boolean deleted
) {
    @Getter
    @RequiredArgsConstructor
    public enum BusinessPartnerType {
        PERSON("1"),
        COMPANY("2");

        private final String id;
    }

    @Builder
    public record Company(
            String name,
            @Nullable
            List<CompanyId> companyIds,
            @Nullable
            String legalForm
    ) {
        public record CompanyId(
                String id,
                String type
        ) {}
    }

    public record Person(
            String firstName,
            String lastName

    ) {}

    @Builder
    public record Address(
            @Nullable
            String street,
            @Nullable
            String number,
            @Nullable
            String zipCode,
            @Nullable
            String city,
            @Nullable
            String region,
            String country,
            @Nullable
            String coName,
            String addressType,
            @Nullable
            PostOfficeBox postOfficeBox
    ) {
        public record PostOfficeBox(
                String number,
                String city,
                String zipCode
        ) {}
    }
}
