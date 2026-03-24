package org.example.trainerworkloadservice.config;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security.api-key")
public record AppSecurityApiKey(
        @NotEmpty
        String header,
        @NotEmpty
        String value
) {
}
