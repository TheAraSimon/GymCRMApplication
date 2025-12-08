package com.example.gymyou.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("notificationService")
public class NotificationServiceHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        boolean notificationSystemOk = checkNotificationSystem();

        if (notificationSystemOk) {
            return Health.up()
                    .withDetail("service", "notification")
                    .withDetail("status", "OK")
                    .build();
        } else {
            return Health.down()
                    .withDetail("service", "notification")
                    .withDetail("error", "Notification service unavailable")
                    .build();
        }
    }

    private boolean checkNotificationSystem() {
        // simulation of work of external notification service
        return true;
    }
}
