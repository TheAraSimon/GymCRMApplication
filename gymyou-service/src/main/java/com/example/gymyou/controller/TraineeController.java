package com.example.gymyou.controller;

import com.example.gymyou.dto.auth.ChangeActiveStatusRequest;
import com.example.gymyou.dto.auth.TraineeRegistrationRequest;
import com.example.gymyou.dto.auth.UserRegistrationResponse;
import com.example.gymyou.dto.trainee.TraineeProfileResponse;
import com.example.gymyou.dto.trainee.TraineeUpdateRequest;
import com.example.gymyou.dto.trainee.UpdateTraineeTrainersRequest;
import com.example.gymyou.dto.trainee.UpdateTraineeTrainersResponse;
import com.example.gymyou.dto.trainer.TrainerProfileSummaryResponse;
import com.example.gymyou.dto.training.TrainingResponse;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.mappers.trainee.TraineeToTraineeProfileResponseMapper;
import com.example.gymyou.service.mappers.trainer.TrainerToTrainerProfileSummaryResponseMapper;
import com.example.gymyou.service.mappers.training.TrainingToTrainingResponseMapper;
import com.example.gymyou.service.trainee.TraineeService;
import com.example.gymyou.service.training.TraineeFilter;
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
@RequestMapping("/api/trainees")
@Tag(name = "Trainees")
@Slf4j
public class TraineeController {

    private final TraineeService traineeService;
    private final TrainingService trainingService;
    private final TrainerToTrainerProfileSummaryResponseMapper trainerToTrainerProfileSummaryResponseMapper;
    private final TraineeToTraineeProfileResponseMapper traineeToTraineeProfileResponseMapper;
    private final TrainingToTrainingResponseMapper trainingToTrainingResponseMapper;

    @PostMapping("/registration")
    @Operation(summary = "Register new trainee")
    public UserRegistrationResponse registerTrainee(
            @Valid @RequestBody TraineeRegistrationRequest request
    ) {
        log.info("txId={} [TraineeController] Register new trainee: {}",
                TransactionContext.getTransactionId(), request.getLastName());
        Trainee trainee = traineeService.create(
                request.getFirstName(),
                request.getLastName(),
                request.getDateOfBirth(),
                request.getAddress()
        );
        return new UserRegistrationResponse(
                trainee.getUsername(),
                trainee.getPassword());
    }

    @GetMapping("/{username}")
    @Operation(summary = "Get trainee profile by username (users required)")
    @SecurityRequirement(name = "bearerAuth")
    public TraineeProfileResponse getTraineeProfile(
            @PathVariable("username") String username
    ) {
        log.info("txId={} [TraineeController] Get trainee profile by username: {}",
                TransactionContext.getTransactionId(), username);

        Trainee trainee = traineeService.getTraineeByUsername(username);
        Set<Trainer> trainers = traineeService.getTraineesTrainersList(username);

        Set<TrainerProfileSummaryResponse> trainerProfileSummaryResponseSet = trainers.stream()
                .map(trainerToTrainerProfileSummaryResponseMapper::mapTrainerToTrainerProfileSummaryResponse)
                .collect(Collectors.toSet());

        return traineeToTraineeProfileResponseMapper
                .mapTraineeToTraineeProfileResponseMapperWithoutUsername(trainee, trainerProfileSummaryResponseSet);
    }

    @PutMapping("/{username}")
    @Operation(summary = "Update trainee profile by username (users required)")
    @SecurityRequirement(name = "bearerAuth")
    public TraineeProfileResponse updateTraineeProfile(
            @PathVariable("username") String username,
            @Valid @RequestBody TraineeUpdateRequest traineeUpdateRequest
    ) {
        log.info("txId={} [TraineeController] Update trainee profile by username: {}",
                TransactionContext.getTransactionId(), username);

        Trainee trainee = traineeService.update(
                username,
                traineeUpdateRequest.getDateOfBirth(),
                traineeUpdateRequest.getAddress(),
                traineeUpdateRequest.getActive()
        );

        Set<Trainer> trainers = traineeService.getTraineesTrainersList(username);

        Set<TrainerProfileSummaryResponse> trainerProfileSummaryResponseSet = trainers.stream()
                .map(trainerToTrainerProfileSummaryResponseMapper::mapTrainerToTrainerProfileSummaryResponse)
                .collect(Collectors.toSet());

        return traineeToTraineeProfileResponseMapper
                .mapTraineeToTraineeProfileResponseMapperWithUsername(trainee, trainerProfileSummaryResponseSet);
    }

    @DeleteMapping("/{username}")
    @Operation(summary = "Delete trainee profile by username (users required)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteTrainee(
            @PathVariable("username") String username
    ) {
        log.info("txId={} [TraineeController] Delete trainee profile by username: {}",
                TransactionContext.getTransactionId(), username);

        traineeService.deleteByUsername(username);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}/trainers/not-assigned")
    @Operation(summary = "Get list of active trainers not assigned to specified trainee (users required)")
    @SecurityRequirement(name = "bearerAuth")
    public List<TrainerProfileSummaryResponse> getNotAssignedTrainers(
            @PathVariable("username") String username
    ) {
        log.info("txId={} [TraineeController] Get list of active trainers not assigned to specified trainee: {}",
                TransactionContext.getTransactionId(), username);

        List<Trainer> trainers = traineeService.findNotAssignedTrainersToTrainee(username);
        return trainers.stream()
                .map(trainerToTrainerProfileSummaryResponseMapper::mapTrainerToTrainerProfileSummaryResponse)
                .toList();
    }

    @PutMapping("/{username}/trainers")
    @Operation(summary = "Update trainee's trainers list (users required)")
    @SecurityRequirement(name = "bearerAuth")
    public UpdateTraineeTrainersResponse updateTraineeTrainers(
            @PathVariable("username") String username,
            @Valid @RequestBody UpdateTraineeTrainersRequest updateTraineeTrainersRequest
    ) {
        log.info("txId={} [TraineeController] Update trainee's trainers list: {}",
                TransactionContext.getTransactionId(), username);

        traineeService.updateTrainersOfTrainee(username, updateTraineeTrainersRequest.getTrainerUsernames());

        Set<Trainer> trainers = traineeService.getTraineesTrainersList(username);

        Set<TrainerProfileSummaryResponse> trainerProfileSummaryResponseSet = trainers.stream()
                .map(trainerToTrainerProfileSummaryResponseMapper::mapTrainerToTrainerProfileSummaryResponse)
                .collect(Collectors.toSet());

        return new UpdateTraineeTrainersResponse(trainerProfileSummaryResponseSet);
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get trainee trainings list with optional filters (users required)")
    @SecurityRequirement(name = "bearerAuth")
    public List<TrainingResponse> getTraineeTrainings(
            @PathVariable("username") String username,
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "trainerName", required = false) String trainerName,
            @RequestParam(name = "trainingType", required = false) TrainingTypeName trainingType
    ) {
        log.info("txId={} [TraineeController] Get trainee trainings list with optional filters: {}",
                TransactionContext.getTransactionId(), username);

        TraineeFilter traineeFilter = new TraineeFilter(from, to, trainerName, trainingType);

        List<Training> trainings = trainingService.findTraineeTrainings(username, traineeFilter);

        return trainings.stream()
                .map(training -> trainingToTrainingResponseMapper.mapTrainingToTrainingResponse(training, training.getTrainerName())).toList();
    }

    @PatchMapping("/{username}/activation")
    @Operation(summary = "Activate or de-activate trainee (users required, non-idempotent)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> changeActivation(
            @PathVariable("username") String username,
            @Valid @RequestBody ChangeActiveStatusRequest request
    ) {
        log.info("txId={} [TraineeController] Activate or de-activate trainee: {}",
                TransactionContext.getTransactionId(), username);

        if (Boolean.TRUE.equals(request.getActive())) {
            traineeService.activate(username);
        } else {
            traineeService.deactivate(username);
        }

        return ResponseEntity.ok().build();
    }
}
