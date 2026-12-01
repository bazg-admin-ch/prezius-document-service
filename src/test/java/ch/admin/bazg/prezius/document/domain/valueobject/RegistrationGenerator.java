package ch.admin.bazg.prezius.document.domain.valueobject;

import ch.admin.bazg.prezius.common.domain.register.MarkType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.UUID;
import java.util.function.UnaryOperator;

@Component
public class RegistrationGenerator {

    public Registration generate() {
        return this.generate(null);
    }

    public Registration generate(final UnaryOperator<Registration.RegistrationBuilder> decorator) {
        final var registration = Registration.builder()
                .id(UUID.randomUUID())
                .businessId("PMRM-021194")
                .documentIdEn(UUID.fromString("01971768-bdbd-7843-8df3-bf1c4fc08870"))
                .documentIdDe(UUID.fromString("01971768-bdbd-7b71-a9ea-fe0b8822c5b1"))
                .documentIdFr(UUID.fromString("01971768-bdbd-7d43-afdd-33ce1e07b0a7"))
                .documentIdIt(UUID.fromString("01971768-bdbd-7a3e-8f88-d241cde5f85b"))
                .businessPartnerId("1000131412")
                .detailType(MarkType.RESPONSIBILITY_MARK)
                .businessPartnerName("Pierre-Alain Christen")
                .businessPartnerStreet("6, rue du Bourg")
                .businessPartnerZipCode("1860")
                .businessPartnerCity("Aigle")
                .registeredOn(LocalDate.of(1996, 7, 25))
                .expiresOn(LocalDate.of(2030, 7, 25))
                .lastRenewalOn(LocalDate.of(2024, 7, 25))
                .deletedOn(null)
                .modifiedAt(LocalDate.of(2025, 1, 15))
                .status(RegistrationStatus.INACTIVE)
                .registrationImageUrl("https://www.shab.ch/static/marken/pv21194.png")
                .registrationUrl("https://metallo-prezioso.example.com/prezius-register/views/mark-registrations/f4c11baf-1a63-4450-b304-c8bd8b7e3f8d")
                .build();

        if (decorator != null) {
            return decorator.apply(registration.toBuilder()).build();
        }
        return registration;
    }
}
