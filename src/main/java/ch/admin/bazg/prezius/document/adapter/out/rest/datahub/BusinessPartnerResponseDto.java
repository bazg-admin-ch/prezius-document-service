package ch.admin.bazg.prezius.document.adapter.out.rest.datahub;

import lombok.Builder;

import javax.annotation.Nullable;
import java.util.List;

@Builder
record BusinessPartnerResponseDto(
        String id,
        String businessPartnerType,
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
        Boolean isDeleted
) {
    public record Person(
            String firstName,
            String lastName

    ) {}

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
        @Builder
        public record PostOfficeBox(
                String number,
                String city,
                String zipCode
        ) {}
    }
}
