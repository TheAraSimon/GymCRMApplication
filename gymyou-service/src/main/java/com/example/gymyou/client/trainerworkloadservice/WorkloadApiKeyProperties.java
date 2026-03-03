package com.example.gymyou.client.trainerworkloadservice;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "workload.api-key")
public record WorkloadApiKeyProperties(
        @NotEmpty
        String header,
        @NotEmpty
        String value
) {
}
