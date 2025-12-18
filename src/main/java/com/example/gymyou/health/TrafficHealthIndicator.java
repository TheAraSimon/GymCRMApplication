package com.example.gymyou.health;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("trafficHealthIndicator")
@RequiredArgsConstructor
public class TrafficHealthIndicator implements HealthIndicator {

    private final TrafficReadinessMonitor monitor;
    private final long maxRequestsPerMinute = 1_000;

    @Override
    public Health health() {
        long lastMinuteRequests = monitor.getLastMinuteRequests();
        if (lastMinuteRequests > maxRequestsPerMinute) {
            return Health.down()
                    .withDetail("reason", "traffic_limit_exceeded")
                    .withDetail("lastMinuteRequests", lastMinuteRequests)
                    .withDetail("maxRequestsPerMinute", maxRequestsPerMinute)
                    .build();
        }
        return Health.up()
                .withDetail("lastMinuteRequests", lastMinuteRequests)
                .withDetail("maxRequestsPerMinute", maxRequestsPerMinute)
                .build();
    }
}
