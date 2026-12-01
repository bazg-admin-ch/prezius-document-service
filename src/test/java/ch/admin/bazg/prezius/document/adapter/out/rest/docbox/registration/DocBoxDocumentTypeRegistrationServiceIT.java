package ch.admin.bazg.prezius.document.adapter.out.rest.docbox.registration;

import ch.admin.bazg.prezius.document.adapter.out.rest.docbox.PreziusDocumentTypeEnum;
import ch.admin.bazg.prezius.document.testenvironment.mocks.ITMockConfiguration;
import lombok.RequiredArgsConstructor;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.util.stream.IntStream;

import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.MOCK_JEAPRESTCLIENT;
import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.MOCK_NOTIFICATION;
import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.TEST_PROFIL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ActiveProfiles({TEST_PROFIL, MOCK_JEAPRESTCLIENT, MOCK_NOTIFICATION})
@SpringBootTest(classes = ITMockConfiguration.class, properties = {"kafka.enabled=false"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
class DocBoxDocumentTypeRegistrationServiceIT {

    private static MockWebServer mockWebServer;
    private final DocBoxDocumentTypeRegistrationService serviceUnderTest;

    @BeforeAll
    static void initialSetup() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start(8888);
    }

    @AfterAll
    static void teardown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void registerDocTypes_whenOk_thenThrowNothing() throws InterruptedException {
        IntStream.range(0, PreziusDocumentTypeEnum.values().length).forEach(i -> mockWebServer.enqueue(new MockResponse().setResponseCode(200)));

        assertDoesNotThrow(this.serviceUnderTest::registerDocTypes);

        for (final PreziusDocumentTypeEnum documentType : PreziusDocumentTypeEnum.values()) {
            final RecordedRequest request = mockWebServer.takeRequest();
            assertThat(request.getPath()).isEqualTo("/docbox-storage-service/api/storage/doc-types/v2/%s".formatted(documentType.name()));
        }
    }
}
