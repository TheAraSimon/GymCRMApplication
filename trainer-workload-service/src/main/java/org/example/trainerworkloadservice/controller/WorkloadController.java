package org.example.trainerworkloadservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import org.example.trainerworkloadservice.dto.WorkloadEventRequest;
import org.example.trainerworkloadservice.logging.TransactionContext;
import org.example.trainerworkloadservice.service.TrainerTrainingSummaryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workload")
@Tag(name = "Trainer workload")
@RequiredArgsConstructor
@Slf4j
public class WorkloadController {
    private final TrainerTrainingSummaryService trainerTrainingSummaryService;

    @PostMapping("/events")
    @Operation(summary = "Add or delete training")
    public ResponseEntity<Void> accept(@Valid @RequestBody WorkloadEventRequest request) {
        trainerTrainingSummaryService.applyEvent(request);
        log.info("txId={} [WorkloadController] Accepting new event request for trainer: {}",
                TransactionContext.getTransactionId(), request.getTrainerUsername());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/summary/{username}")
    @Operation(summary = "Get trainer workload summary")
    public ResponseEntity<MonthlyWorkloadResponse> summary(@PathVariable String username) {
        log.info("txId={} [WorkloadController] Requesting summary for trainer: {}",
                TransactionContext.getTransactionId(), username);
        return ResponseEntity.ok(trainerTrainingSummaryService.getTrainerMonthlySummary(username));
    }
}
