package ch.admin.bazg.prezius.document.adapter.out.rest.docbox;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("adapter.docbox")
record DocboxRestProperties(
        @NotBlank String clientId,
        @NotBlank @URL(regexp = ".*[^/]") String apiUrl,
        @NotNull DocucomSourceEnvironmentEnum sourceEnvironment
) {}
