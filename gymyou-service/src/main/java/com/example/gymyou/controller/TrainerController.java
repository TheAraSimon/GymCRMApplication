package com.example.gymyou.controller;

import com.example.gymyou.dto.auth.ChangeActiveStatusRequest;
import com.example.gymyou.dto.auth.TrainerRegistrationRequest;
import com.example.gymyou.dto.auth.UserRegistrationResponse;
import com.example.gymyou.dto.trainee.TraineeProfileSummaryResponse;
import com.example.gymyou.dto.trainer.TrainerProfileResponse;
import com.example.gymyou.dto.trainer.TrainerUpdateRequest;
import com.example.gymyou.dto.training.TrainingResponse;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Training;
import com.example.gymyou.service.mappers.trainee.TraineeToTraineeProfileSummaryResponseMapper;
import com.example.gymyou.service.mappers.trainer.TrainerToTrainerProfileResponseMapper;
import com.example.gymyou.service.mappers.training.TrainingToTrainingResponseMapper;
import com.example.gymyou.service.trainer.TrainerService;
import com.example.gymyou.service.training.TrainerFilter;
import com.example.gymyou.service.training.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trainers")
@Tag(name = "Trainers")
@Slf4j
public class TrainerController {

    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final TraineeToTraineeProfileSummaryResponseMapper traineeToTraineeProfileSummaryResponseMapper;
    private final TrainerToTrainerProfileResponseMapper trainerToTrainerProfileResponseMapper;
    private final TrainingToTrainingResponseMapper trainingToTrainingResponseMapper;

    @PostMapping("/registration")
    @Operation(summary = "Register new trainer")
    public UserRegistrationResponse registerTrainer(
            @Valid @RequestBody TrainerRegistrationRequest request
    ) {
        log.info("txId={} [TrainerController] Register new trainer: {}",
                TransactionContext.getTransactionId(), request.getLastName());
        Trainer trainer = trainerService.create(
                request.getFirstName(),
                request.getLastName(),
                request.getSpecialization()
        );
        return new UserRegistrationResponse(
                trainer.getUsername(),
                trainer.getPassword());
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get trainer profile by username (users required)")
    @SecurityRequirement(name = "bearerAuth")
    public TrainerProfileResponse getTrainerProfile(
            @PathVariable("username") String username) {
        log.info("txId={} [TrainerController] Get trainer profile by username: {}",
                TransactionContext.getTransactionId(), username);

        Trainer trainer = trainerService.getTrainerByUsername(username);
        Set<Trainee> trainees = trainerService.getTrainersTraineesList(username);

        Set<TraineeProfileSummaryResponse> traineeProfileSummaryResponseSet = trainees.stream()
                .map(traineeToTraineeProfileSummaryResponseMapper::mapTraineeToTraineeProfileSummaryResponse)
                .collect(Collectors.toSet());

        return trainerToTrainerProfileResponseMapper
                .mapTrainerToTrainerProfileResponseMapperWithoutUsername(trainer, traineeProfileSummaryResponseSet);
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update trainer profile (users required, specialization is read-only)")
    @SecurityRequirement(name = "bearerAuth")
    public TrainerProfileResponse updateTrainerProfile(
            @PathVariable("username") String username,
            @Valid @RequestBody TrainerUpdateRequest trainerUpdateRequest
    ) {
        log.info("txId={} [TrainerController] Update trainer profile by username: {}",
                TransactionContext.getTransactionId(), username);

        Trainer trainer = trainerService.update(
                username,
                trainerUpdateRequest.getSpecialization(),
                trainerUpdateRequest.getActive()
        );

        Set<Trainee> trainees = trainerService.getTrainersTraineesList(username);
        Set<TraineeProfileSummaryResponse> traineeProfileSummaryResponseSet = trainees.stream()
                .map(traineeToTraineeProfileSummaryResponseMapper::mapTraineeToTraineeProfileSummaryResponse)
                .collect(Collectors.toSet());

        return trainerToTrainerProfileResponseMapper
                .mapTrainerToTrainerProfileResponseMapperWithUsername(trainer, traineeProfileSummaryResponseSet);
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get trainer trainings list with optional filters (users required)")
    @SecurityRequirement(name = "bearerAuth")
    public List<TrainingResponse> getTrainerTrainings(
            @PathVariable("username") String username,
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "traineeName", required = false) String traineeName
    ) {
        log.info("txId={} [TrainerController] Get trainer trainings list with optional filters: {}",
                TransactionContext.getTransactionId(), username);

        TrainerFilter trainerFilter = new TrainerFilter(from, to, traineeName);
        List<Training> trainings = trainingService.findTrainerTrainings(username, trainerFilter);

        return trainings.stream()
                .map(training -> trainingToTrainingResponseMapper.mapTrainingToTrainingResponse(training, training.getTraineeName())).toList();
    }

    @PatchMapping("/{username}/activation")
    @Operation(summary = "Activate or de-activate trainer (users required, non-idempotent)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> changeActivation(
            @PathVariable("username") String username,
            @Valid @RequestBody ChangeActiveStatusRequest request
    ) {
        log.info("txId={} [TrainerController] Activate or de-activate trainer: {}",
                TransactionContext.getTransactionId(), username);

        if (Boolean.TRUE.equals(request.getActive())) {
            trainerService.activate(username);
        } else {
            trainerService.deactivate(username);
        }

        return ResponseEntity.ok().build();
    }
}
