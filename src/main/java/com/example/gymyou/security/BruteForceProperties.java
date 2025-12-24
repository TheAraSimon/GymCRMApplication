package com.example.gymyou.security;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Getter
@Validated
@RequiredArgsConstructor
@ConfigurationProperties(prefix = "app.security.bruteforce")
public class BruteForceProperties {

    @Min(1)
    private final int maxAttempts;
    @NotNull
    private final Duration lockMinutes;
}
