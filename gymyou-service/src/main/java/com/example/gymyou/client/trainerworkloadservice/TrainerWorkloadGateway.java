package com.example.gymyou.client.trainerworkloadservice;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerWorkloadGateway {

    private final TrainerWorkloadServiceClient client;

    @CircuitBreaker(name = "trainer-workload-service", fallbackMethod = "sendEventFallback")
    public void sendEvent(WorkloadEventRequest request) {
        client.sendEvent(request);
    }

    @SuppressWarnings("unused")
    private void sendEventFallback(WorkloadEventRequest request, Throwable t) {
        log.warn("trainer-workload-service unavailable, skipping event. reason={}", t.toString());}
}

