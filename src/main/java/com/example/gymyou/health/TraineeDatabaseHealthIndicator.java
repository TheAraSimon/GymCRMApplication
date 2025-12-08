package com.example.gymyou.health;

import com.example.gymyou.repository.TraineeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("traineeDatabase")
@RequiredArgsConstructor
public class TraineeDatabaseHealthIndicator implements HealthIndicator {

    private final TraineeRepository traineeRepository;

    @Override
    public Health health() {
        try {
            long count = traineeRepository.count();
            return Health.up()
                    .withDetail("entity", "trainee")
                    .withDetail("rows", count)
                    .build();
        } catch (Exception ex) {
            return Health.down()
                    .withDetail("entity", "trainee")
                    .withDetail("error", ex.getMessage())
                    .build();
        }
    }
}
