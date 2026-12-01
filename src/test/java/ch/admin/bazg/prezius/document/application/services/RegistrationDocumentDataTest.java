package ch.admin.bazg.prezius.document.application.services;

import ch.admin.bazg.prezius.document.application.services.RegistrationDocumentDataProvider.RegistrationDocumentData;
import ch.admin.bazg.prezius.document.domain.valueobject.BusinessPartner;
import ch.admin.bazg.prezius.document.domain.valueobject.Registration;
import ch.admin.bazg.prezius.document.generators.BusinessPartnerGenerator;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationDocumentDataTest {

    @Test
    void givenSameInstance_whenCompared_thenInstancesAreEqual() {
        final RegistrationDocumentData data =
                new RegistrationDocumentData(null, Optional.empty(), null, new byte[]{1, 2, 3});

        assertThat(data.equals(data)).isTrue();
    }

    @Test
    void givenNonRegistrationDocumentDataObject_whenCompared_thenInstancesAreNotEqual() {
        final RegistrationDocumentData data =
                new RegistrationDocumentData(null, Optional.empty(), null, new byte[]{1, 2, 3});

        assertThat(data.equals(null)).isFalse();
        assertThat(data.equals(new Object())).isFalse();
    }

    @Test
    void givenEqualImageContents_whenComparing_thenInstancesAreEqualWithSameHashCode() {
        final RegistrationDocumentData first =
                new RegistrationDocumentData(null, Optional.empty(), null, new byte[]{1, 2, 3});
        final RegistrationDocumentData second =
                new RegistrationDocumentData(null, Optional.empty(), null, new byte[]{1, 2, 3});

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    void givenNullImage_whenComparingAndFormatting_thenNullImageIsHandled() {
        final RegistrationDocumentData first =
                new RegistrationDocumentData(null, Optional.empty(), null, null);
        final RegistrationDocumentData second =
                new RegistrationDocumentData(null, Optional.empty(), null, null);

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
        assertThat(first).hasToString("RegistrationDocumentData[registration=null, businessPartner=Optional.empty, "
                + "registrationDocumentBusinessPartner=null, registrationImageAsBase64Bytes=null]");
    }

    @Test
    void givenDifferentImageContents_whenComparing_thenInstancesAreNotEqual() {
        final RegistrationDocumentData first =
                new RegistrationDocumentData(null, Optional.empty(), null, new byte[]{1, 2, 3});
        final RegistrationDocumentData second =
                new RegistrationDocumentData(null, Optional.empty(), null, new byte[]{1, 2, 4});

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void givenDifferentObjectComponents_whenCompared_thenInstancesAreNotEqual() {
        final byte[] imageBytes = {1, 2, 3};
        final BusinessPartner businessPartner = BusinessPartnerGenerator.generate();
        final RegistrationDocumentData base =
                new RegistrationDocumentData(null, Optional.empty(), null, imageBytes);

        assertThat(base.equals(new RegistrationDocumentData(
                Registration.builder().build(),
                Optional.empty(),
                null,
                imageBytes
        ))).isFalse();
        assertThat(base.equals(new RegistrationDocumentData(
                null,
                Optional.of(businessPartner),
                null,
                imageBytes
        ))).isFalse();
        assertThat(base.equals(new RegistrationDocumentData(
                null,
                Optional.empty(),
                businessPartner,
                imageBytes
        ))).isFalse();
    }

    @Test
    void givenImageContents_whenConvertingToString_thenStringContainsTheByteValues() {
        final RegistrationDocumentData data =
                new RegistrationDocumentData(null, Optional.empty(), null, new byte[]{1, 2, 3});

        assertThat(data)
                .hasToString("RegistrationDocumentData[registration=null, businessPartner=Optional.empty, "
                        + "registrationDocumentBusinessPartner=null, registrationImageAsBase64Bytes=[1, 2, 3]]");
    }
}
