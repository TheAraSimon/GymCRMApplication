package com.example.gymyou.controller;

import com.example.gymyou.client.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.gymyou.dto.training.AddTrainingRequest;
import com.example.gymyou.dto.training.TrainingTypeResponse;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.service.training.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trainings")
@Tag(name = "Trainings")
@RequiredArgsConstructor
@Slf4j
public class TrainingController {
    private final TrainingService trainingService;

    @PostMapping("")
    @Operation(summary = "Add training (users required)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> addTraining(
            @Valid @RequestBody AddTrainingRequest request
    ) {
        log.info("txId={} [TrainingController] Add training",
                TransactionContext.getTransactionId());

        trainingService.create(
                request.getTraineeUsername(),
                request.getTrainerUsername(),
                request.getTrainingName(),
                request.getTrainingDate(),
                request.getTrainingType(),
                request.getDurationMinutes()
        );

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete training (id required)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteTraining(
            @PathVariable("id") Long id
    ) {
        log.info("txId={} [TrainingController] Delete training by id: {}",
                TransactionContext.getTransactionId(), id);
        trainingService.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/types")
    @Operation(summary = "Get list of available training types (users required)")
    @SecurityRequirement(name = "bearerAuth")
    public List<TrainingTypeResponse> getTrainingTypes() {
        log.info("txId={} [TrainingController] Get list of available training types",
                TransactionContext.getTransactionId());
        return trainingService.getTrainingTypes().stream()
                .map(TrainingTypeResponse::new)
                .toList();
    }

    @GetMapping("/summary/{username}")
    @Operation(summary = "Get trainer monthly workload summary")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<MonthlyWorkloadResponse> getTrainerMonthlySummary(
            @PathVariable String username
    ) {
        log.info("txId={} [TrainingController] Get workload summary for trainer={}",
                TransactionContext.getTransactionId(), username);

        return ResponseEntity.ok(
                trainingService.getTrainerMonthlySummary(username)
        );
    }
}
