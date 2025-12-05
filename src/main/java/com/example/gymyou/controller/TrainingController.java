package com.example.gymyou.controller;

import com.example.gymyou.dto.training.AddTrainingRequest;
import com.example.gymyou.dto.training.TrainingTypeResponse;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.service.users.BasicAuthParser;
import com.example.gymyou.service.users.Credentials;
import com.example.gymyou.service.training.TrainingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trainings")
@Api(tags = "Trainings")
@RequiredArgsConstructor
@Slf4j
public class TrainingController {
    private final TrainingService trainingService;
    private final BasicAuthParser basicAuthParser;

    @PostMapping("/add")
    @ApiOperation("Add training (users required)")
    public ResponseEntity<Void> addTraining(
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody AddTrainingRequest request
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TrainingController] Add training for: {}",
                TransactionContext.getTransactionId(), credentials.username());

        trainingService.create(
                credentials.username(),
                credentials.password(),
                request.getTraineeUsername(),
                request.getTrainerUsername(),
                request.getTrainingName(),
                request.getTrainingDate(),
                request.getTrainingType(),
                request.getDurationMinutes()
        );

        return ResponseEntity.ok().build();
    }

    @GetMapping("/types")
    @ApiOperation("Get list of available training types (users required)")
    public List<TrainingTypeResponse> getTrainingTypes(@RequestHeader("Authorization") String authorization) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TrainingController] Get list of available training types for: {}",
                TransactionContext.getTransactionId(), credentials.username());
        return trainingService.getTrainingTypes(credentials.username(), credentials.password()).stream()
                .map(TrainingTypeResponse::new)
                .toList();
    }
}
