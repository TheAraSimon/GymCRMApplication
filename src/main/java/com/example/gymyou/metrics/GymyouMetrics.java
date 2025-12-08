package com.example.gymyou.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GymyouMetrics {

    private final MeterRegistry meterRegistry;
    private Counter traineeRegistrationCounter;
    private Counter trainerRegistrationCounter;
    private Counter loginFailureCounter;

    @PostConstruct
    void init() {
        traineeRegistrationCounter = Counter.builder("gymyou_trainee_registrations_total")
                .description("Total number of trainee registrations")
                .tag("app", "gymyou")
                .register(meterRegistry);

        trainerRegistrationCounter = Counter.builder("gymyou_trainer_registrations_total")
                .description("Total number of trainer registrations")
                .tag("app", "gymyou")
                .register(meterRegistry);

        loginFailureCounter = Counter.builder("gymyou_login_failures_total")
                .description("Total number of failed login attempts")
                .tag("app", "gymyou")
                .register(meterRegistry);
    }

    public void incrementTraineeRegistration() {
        traineeRegistrationCounter.increment();
    }

    public void incrementTrainerRegistration() {
        trainerRegistrationCounter.increment();
    }

    public void incrementLoginFailure() {
        loginFailureCounter.increment();
    }
}
