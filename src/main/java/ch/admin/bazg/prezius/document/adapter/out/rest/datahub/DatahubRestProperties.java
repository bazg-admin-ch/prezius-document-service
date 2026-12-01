package ch.admin.bazg.prezius.document.adapter.out.rest.datahub;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("adapter.datahub")
record DatahubRestProperties(
    @NotBlank String clientId,
    @NotBlank @URL(regexp = ".*[^/]") String apiUrl
) {}
