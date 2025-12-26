package com.example.gymyou.config;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Getter
@Validated
@RequiredArgsConstructor
@ConfigurationProperties(prefix = "app.cors")
public class CorsProperties {

    @NotEmpty
    private final List<String> allowedOrigins;
    @NotEmpty
    private final List<String> allowedMethods;
    @NotEmpty
    private final List<String> allowedHeaders;
    private final boolean allowCredentials;
}
