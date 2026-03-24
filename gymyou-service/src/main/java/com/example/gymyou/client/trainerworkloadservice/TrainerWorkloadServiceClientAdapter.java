package com.example.gymyou.client.trainerworkloadservice;

import com.example.gymyou.client.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.gymyou.client.trainerworkloadservice.dto.WorkloadEventRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerWorkloadServiceClientAdapter {

    private final TrainerWorkloadServiceClient client;

    @CircuitBreaker(name = "trainer-workload-service", fallbackMethod = "handleSendEventFailure")
    public void sendEvent(WorkloadEventRequest request) {
        client.sendEvent(request);
    }

    @SuppressWarnings("unused")
    private void handleSendEventFailure(WorkloadEventRequest request, Throwable t) {
        log.warn("Trainer workload service is unavailable, failing request. reason={}", t.toString());
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Trainer workload service is unavailable",
                t);
    }

    @CircuitBreaker(name = "trainer-workload-service", fallbackMethod = "handleGetSummaryFailure")
    public MonthlyWorkloadResponse getSummary(String username) {
        return client.getSummary(username);
    }

    @SuppressWarnings("unused")
    private MonthlyWorkloadResponse handleGetSummaryFailure(String username, Throwable t) {
        log.warn("Trainer workload service is unavailable, failing request. username={}, reason={}",
                username, t.toString());
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Trainer workload service is unavailable",
                t);
    }
}

