package ch.admin.bazg.prezius.document.adapter.out.rest.datahub;

import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Profile("datahub-mock")
@Component
@Slf4j
class MockDataHubBusinessPartnerRestAdapter implements GetBusinessPartnerPort {

    private record MockBusinessPartner(String id, String name) {}

    private final List<MockBusinessPartner> sampleBps = Arrays.asList(
            new MockBusinessPartner("1000131412", "Altersheim Mels"),
            new MockBusinessPartner("1000131417", "BAUMET AG"),
            new MockBusinessPartner("1000131418", "MET Asset Management Holding AG"),
            new MockBusinessPartner("1000131419", "Bricona met GmbH"),
            new MockBusinessPartner("1000131423", "Verein Schlau"),
            new MockBusinessPartner("1000131422", "Benita Edel"),
            new MockBusinessPartner("1000096366", "Pinguin Test 1 CS"),
            new MockBusinessPartner("1000096367", "Pinguin Test 2 CS"),
            new MockBusinessPartner("1000096368", "Pinguin Test 3 CS"));

    @Override
    public Optional<BusinessPartner> getById(final String id) {
        log.info("Mock business partner service 'getById' with id {}", id);
        return sampleBps.stream()
                        .filter(bp -> bp.id().equals(id))
                        .findFirst()
                        .map(this::createBusinessPartner);
    }

    private BusinessPartner createBusinessPartner(final MockBusinessPartner bp) {
        return new BusinessPartner(
                bp.id,
                BusinessPartner.BusinessPartnerType.COMPANY,
                new BusinessPartner.Person(bp.name(), bp.name()),
                new BusinessPartner.Company(bp.name(), null, null),
                new BusinessPartner.Address(
                        "Bahnhofstrasse",
                        "1",
                        "8888",
                        "Mels",
                        "SG",
                        "CH",
                        null,
                        "addressType",
                        null),
                "phoneNumber",
                "phoneNumberCountryCode",
                "email@doesntexists.ch",
                "DE",
                "taxNumber",
                "segmentation",
                false
        );
    }
}
