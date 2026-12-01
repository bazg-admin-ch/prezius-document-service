package ch.admin.bazg.prezius.document.generators;

import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;

import java.util.List;

public class BusinessPartnerGenerator {

    public static BusinessPartner generate() {
        return generate(BusinessPartner.BusinessPartnerType.PERSON);
    }

    public static BusinessPartner generate(final BusinessPartner.BusinessPartnerType businessPartnerType) {
        return generate(businessPartnerType, generateAddress());
    }

    public static BusinessPartner generate(final BusinessPartner.BusinessPartnerType businessPartnerType, final BusinessPartner.Address address) {
        return new BusinessPartner("id", businessPartnerType, generatePerson(), generateCompany(), address, "PhoneNumber", "+41", "email@example.com", "DE", "TaxNumber", null,
                                   null);
    }

    private static BusinessPartner.Person generatePerson() {
        return new BusinessPartner.Person("FirstName", "LastName");
    }

    private static BusinessPartner.Company generateCompany() {
        return new BusinessPartner.Company("CompanyName", List.of(), "LegalForm");
    }

    private static BusinessPartner.Address generateAddress() {
        return new BusinessPartner.Address("Street", "Number", "ZipCode", "City", "Region", "Country", null, "addressType", null);
    }
}
