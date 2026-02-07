package com.example.gymyou.health;

import com.example.gymyou.logging.TransactionIdFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.availability.AvailabilityChangeEvent;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

@Component
@RequiredArgsConstructor
public class TrafficReadinessMonitor {

    private final TransactionIdFilter filter;
    private final ApplicationContext applicationContext;
    private final AtomicLong lastMinuteRequests = new AtomicLong(0);
    private final long maxRequestsPerMinute = 1_000;

    @Scheduled(fixedRate = 60_000, initialDelay = 0)
    public void sample() {
        long requestsPerMinute = filter.drain();
        lastMinuteRequests.set(requestsPerMinute);

        if (requestsPerMinute > maxRequestsPerMinute) {
            AvailabilityChangeEvent.publish(applicationContext, ReadinessState.REFUSING_TRAFFIC);
        } else {
            AvailabilityChangeEvent.publish(applicationContext, ReadinessState.ACCEPTING_TRAFFIC);
        }
    }

    public long getLastMinuteRequests() {
        return lastMinuteRequests.get();
    }
}