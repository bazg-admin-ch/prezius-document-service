package ch.admin.bazg.prezius.document.application.services;

import ch.admin.bazg.prezius.document.application.ports.out.GetBusinessPartnerPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetImageFromShabPort;
import ch.admin.bazg.prezius.document.application.ports.out.GetRegistrationPort;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.domain.valueobject.RegistrationGenerator;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ActiveProfiles("test")
@SpringBootTest(classes = RegistrationDocumentDataProvider.class)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class RegistrationDocumentDataProviderIT {

    @MockitoBean
    private GetImageFromShabPort getImageFromShabPort;
    @MockitoBean
    private GetRegistrationPort getRegistrationPort;
    @MockitoBean
    private GetBusinessPartnerPort getBusinessPartnerPort;

    private final RegistrationDocumentDataProvider providerUnderTest;
    private final RegistrationGenerator registrationGenerator = new RegistrationGenerator();

    @Test
    void givenShabImageAndExistingBusinessPartner_whenGetById_thenUseShabImageAndBusinessPartner() {
        final String registrationId = "registrationId";
        final String imageUrl = "https://www.shab.ch/static/marken/pv368.png";
        final byte[] imageBytes = "Image".getBytes(StandardCharsets.UTF_8);
        final Registration registration = registrationGenerator.generate(r -> r.registrationImageUrl(imageUrl));
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate().toBuilder()
                                                                        .id(registration.businessPartnerId())
                                                                        .build();

        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);
        when(getImageFromShabPort.downloadImageAsBase64Bytes(imageUrl)).thenReturn(imageBytes);
        when(getBusinessPartnerPort.getById(registration.businessPartnerId())).thenReturn(Optional.of(businessPartner));

        final RegistrationDocumentDataProvider.RegistrationDocumentData result = providerUnderTest.getById(registrationId);

        assertThat(result.registration()).isEqualTo(registration);
        assertThat(result.businessPartner()).contains(businessPartner);
        assertThat(result.registrationDocumentBusinessPartner()).isEqualTo(businessPartner);
        assertThat(result.registrationImageAsBase64Bytes()).isEqualTo(imageBytes);
        verify(getImageFromShabPort).downloadImageAsBase64Bytes(imageUrl);
        verify(getRegistrationPort, never()).downloadImage(any());
    }

    @Test
    void givenRegisterServiceImage_whenGetById_thenUseRegisterServiceImage() {
        final String registrationId = "registrationId";
        final String imageUrl = "http://localhost:8690/prezius-register/public-api/mark-images/RESPONSIBILITY_MARK/368";
        final byte[] imageBytes = "Image".getBytes(StandardCharsets.UTF_8);
        final Registration registration = registrationGenerator.generate(r -> r.registrationImageUrl(imageUrl));

        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);
        when(getRegistrationPort.downloadImage(imageUrl)).thenReturn(imageBytes);
        when(getBusinessPartnerPort.getById(registration.businessPartnerId())).thenReturn(Optional.empty());

        final RegistrationDocumentDataProvider.RegistrationDocumentData result = providerUnderTest.getById(registrationId);

        assertThat(result.registrationImageAsBase64Bytes()).isEqualTo(imageBytes);
        assertThat(result.businessPartner()).isEmpty();
        assertThat(result.registrationDocumentBusinessPartner().company().name())
                .isEqualTo(registration.businessPartnerName());
        verify(getRegistrationPort).downloadImage(imageUrl);
        verify(getImageFromShabPort, never()).downloadImageAsBase64Bytes(any());
    }

    @Test
    void givenRegistrationWithoutImageOrBusinessPartner_whenGetById_thenUseLegacyBusinessPartnerData() {
        final String registrationId = "registrationId";
        final Registration registration = registrationGenerator.generate(r -> r
                .registrationImageUrl(null)
                .businessPartnerId(null)
        );

        when(getRegistrationPort.getById(registrationId)).thenReturn(registration);

        final RegistrationDocumentDataProvider.RegistrationDocumentData result = providerUnderTest.getById(registrationId);
        final BusinessPartner legacyBusinessPartner = result.registrationDocumentBusinessPartner();

        assertThat(result.registrationImageAsBase64Bytes()).isNull();
        assertThat(result.businessPartner()).isEmpty();
        assertThat(legacyBusinessPartner.id()).isNull();
        assertThat(legacyBusinessPartner.businessPartnerType()).isEqualTo(BusinessPartner.BusinessPartnerType.COMPANY);
        assertThat(legacyBusinessPartner.company().name()).isEqualTo(registration.businessPartnerName());
        assertThat(legacyBusinessPartner.address().street()).isEqualTo(registration.businessPartnerStreet());
        assertThat(legacyBusinessPartner.address().zipCode()).isEqualTo(registration.businessPartnerZipCode());
        assertThat(legacyBusinessPartner.address().city()).isEqualTo(registration.businessPartnerCity());
        verify(getImageFromShabPort, never()).downloadImageAsBase64Bytes(any());
        verify(getRegistrationPort, never()).downloadImage(any());
        verify(getBusinessPartnerPort, never()).getById(any());
    }
}
