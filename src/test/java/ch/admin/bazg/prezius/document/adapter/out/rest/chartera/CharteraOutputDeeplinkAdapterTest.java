package ch.admin.bazg.prezius.document.adapter.out.rest.chartera;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CharteraOutputDeeplinkAdapterTest {

    @Test
    void givenSourceAndDocumentType_whenGetDocumentDeeplink_thenBuildOutputDocumentLink() {
        final var adapterUnderTest = new CharteraOutputDeeplinkAdapter(
                new CharteraOutputProperties("https://chartera-output.example")
        );

        final String result = adapterUnderTest.getDocumentDeeplink("registration-123", "MBGDB");

        assertThat(result).isEqualTo(
                "https://chartera-output.example/output/deeplink/documents?sourceId=registration-123&docTypeId=MBGDB"
        );
    }
}
