package ch.admin.bazg.prezius.document.adapter.out.rest.chartera;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("adapter.chartera-output")
record CharteraOutputProperties(
        @NotBlank @URL(regexp = ".*[^/]") String uiBaseUrl
) {
}
