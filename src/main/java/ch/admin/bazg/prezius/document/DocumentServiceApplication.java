package ch.admin.bazg.prezius.document;

import ch.admin.bazg.prezius.PreziusBatchCreatedEvent;
import ch.admin.bazg.prezius.PreziusBillingCreatedEvent;
import ch.admin.bazg.prezius.PreziusFileUploadedEvent;
import ch.admin.bazg.prezius.PreziusOrderMaterialSentEvent;
import ch.admin.bazg.prezius.PreziusPositionAnalysisDoneEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationCreatedEvent;
import ch.admin.bazg.prezius.event.registration.documentoutdated.v1.PreziusRegistrationDocumentOutdatedEvent;
import ch.admin.bazg.prezius.event.registration.v1.PreziusRegistrationUpdatedEvent;
import ch.admin.bit.jeap.messaging.annotations.JeapMessageConsumerContracts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.resilience.annotation.EnableResilientMethods;

@SpringBootApplication
@EntityScan
@EnableJpaRepositories
@EnableResilientMethods
@Slf4j
@JeapMessageConsumerContracts({
        PreziusBatchCreatedEvent.TypeRef.class,
        PreziusOrderMaterialSentEvent.TypeRef.class,
        PreziusBillingCreatedEvent.TypeRef.class,
        PreziusFileUploadedEvent.TypeRef.class,
        PreziusRegistrationCreatedEvent.TypeRef.class,
        PreziusRegistrationUpdatedEvent.TypeRef.class,
        PreziusRegistrationDocumentOutdatedEvent.TypeRef.class,
        PreziusPositionAnalysisDoneEvent.TypeRef.class
})
public class DocumentServiceApplication {
    public static void main(final String[] args) {

        final Environment env = SpringApplication.run(DocumentServiceApplication.class, args).getEnvironment();

        log.info("""
                        
                        ----------------------------------------------------------
                        \t{} is running!
                        \tSwaggerUI:\thttp://localhost:{}{}/swagger-ui.html
                        \tProfile(s):\t{}
                        ----------------------------------------------------------
                        """,
                env.getProperty("spring.application.name"),
                env.getProperty("server.port"),
                env.getProperty("server.servlet.context-path"),
                env.getActiveProfiles());
    }
}
