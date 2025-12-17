package com.example.gymyou.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {
    @Bean("traineeRegistrationCounter")
    public Counter traineeRegistrationCounter(MeterRegistry registry) {
        return Counter.builder("gymyou_trainee_registrations_total")
                .description("Total number of trainee registrations")
                .tag("app", "gymyou")
                .register(registry);
    }

    @Bean("trainerRegistrationCounter")
    public Counter trainerRegistrationCounter(MeterRegistry registry) {
        return Counter.builder("gymyou_trainer_registrations_total")
                .description("Total number of trainer registrations")
                .tag("app", "gymyou")
                .register(registry);
    }

    @Bean("loginFailureCounter")
    public Counter loginFailureCounter(MeterRegistry registry) {
        return Counter.builder("gymyou_login_failures_total")
                .description("Total number of failed login attempts")
                .tag("app", "gymyou")
                .register(registry);
    }
}
