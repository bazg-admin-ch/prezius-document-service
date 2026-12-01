package ch.admin.bazg.prezius.document.testenvironment;

import au.com.dius.pact.consumer.junit.MockServerConfig;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import ch.admin.bazg.prezius.document.testenvironment.mocks.ITMockConfiguration;
import ch.admin.bit.jeap.security.test.client.configuration.JeapOAuth2IntegrationTestClientConfiguration;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.MOCK_NOTIFICATION;
import static ch.admin.bazg.prezius.document.testenvironment.mocks.MockProfiles.TEST_PROFIL;

@ActiveProfiles({TEST_PROFIL, MOCK_NOTIFICATION})
@SpringBootTest(
        classes = ITMockConfiguration.class,
        properties = {
                "logging.level.au.com.dius.pact=DEBUG"
        }
)
@ExtendWith(PactConsumerTestExt.class)
@Import({JeapOAuth2IntegrationTestClientConfiguration.class})
@MockServerConfig(hostInterface = "localhost", port = "8888")
public abstract class PactConsumerBaseTest {
        public static final String CONSUMER = "bazg-prezius-document-service";

}
