package ch.admin.bazg.prezius.document.config;

import ch.admin.bazg.prezius.document.DocumentServiceApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationPropertiesScan(basePackageClasses = DocumentServiceApplication.class)
public class PropertiesScanConfig {
}