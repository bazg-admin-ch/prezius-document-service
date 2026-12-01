package ch.admin.bazg.prezius.document.testenvironment;

import ch.admin.bit.jeap.messaging.avro.security.AvroClassSecurity;
import org.junit.jupiter.api.BeforeAll;

public abstract class AvroClassSecurityTestSupport {

    @BeforeAll
    protected static void installAvroClassWhitelist() {
        AvroClassSecurity.installDefaultIfMissing();
    }
}
