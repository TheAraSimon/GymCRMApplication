package org.example.trainerworkloadservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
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

    @GetMapping("/summary/{username}")
    @Operation(summary = "Get trainer workload summary")
    public ResponseEntity<MonthlyWorkloadResponse> summary(@PathVariable String username) {
        log.info("txId={} [WorkloadController] Requesting summary for trainer: {}",
                TransactionContext.getTransactionId(), username);
        return ResponseEntity.ok(trainerTrainingSummaryService.getTrainerMonthlySummary(username));
    }
}
