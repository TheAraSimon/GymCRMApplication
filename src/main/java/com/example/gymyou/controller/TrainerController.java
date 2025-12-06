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
import com.example.gymyou.service.users.BasicAuthParser;
import com.example.gymyou.service.users.Credentials;
import com.example.gymyou.service.trainer.TrainerService;
import com.example.gymyou.service.training.TrainerFilter;
import com.example.gymyou.service.training.TrainingService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
@Api(tags = "Trainers")
@Slf4j
public class TrainerController {

    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final BasicAuthParser basicAuthParser;
    private final TraineeToTraineeProfileSummaryResponseMapper traineeToTraineeProfileSummaryResponseMapper;
    private final TrainerToTrainerProfileResponseMapper trainerToTrainerProfileResponseMapper;
    private final TrainingToTrainingResponseMapper trainingToTrainingResponseMapper;

    @PostMapping("/registration")
    @ApiOperation("Register new trainer")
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
    @ApiOperation("Get trainer profile by username (users required)")
    public TrainerProfileResponse getTrainerProfile(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TrainerController] Get trainer profile by username: {}",
                TransactionContext.getTransactionId(), credentials.username());

        Trainer trainer = trainerService.getTrainerByUsername(username, credentials.password());
        Set<Trainee> trainees = trainerService.getTrainersTraineesList(username, credentials.password());

        Set<TraineeProfileSummaryResponse> traineeProfileSummaryResponseSet = trainees.stream()
                .map(traineeToTraineeProfileSummaryResponseMapper::mapTraineeToTraineeProfileSummaryResponse)
                .collect(Collectors.toSet());

        return trainerToTrainerProfileResponseMapper
                .mapTrainerToTrainerProfileResponseMapperWithoutUsername(trainer, traineeProfileSummaryResponseSet);
    }

    @PutMapping("/{username}")
    @ApiOperation("Update trainer profile (users required, specialization is read-only)")
    public TrainerProfileResponse updateTrainerProfile(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody TrainerUpdateRequest trainerUpdateRequest
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TrainerController] Update trainer profile by username: {}",
                TransactionContext.getTransactionId(), credentials.username());
        basicAuthParser.ensureSameUser(username, credentials);

        Trainer trainer = trainerService.update(
                username,
                credentials.password(),
                trainerUpdateRequest.getSpecialization(),
                trainerUpdateRequest.getActive()
        );

        Set<Trainee> trainees = trainerService.getTrainersTraineesList(username, credentials.password());
        Set<TraineeProfileSummaryResponse> traineeProfileSummaryResponseSet = trainees.stream()
                .map(traineeToTraineeProfileSummaryResponseMapper::mapTraineeToTraineeProfileSummaryResponse)
                .collect(Collectors.toSet());

        return trainerToTrainerProfileResponseMapper
                .mapTrainerToTrainerProfileResponseMapperWithUsername(trainer, traineeProfileSummaryResponseSet);
    }

    @GetMapping("/{username}/trainings")
    @ApiOperation("Get trainer trainings list with optional filters (users required)")
    public List<TrainingResponse> getTrainerTrainings(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "traineeName", required = false) String traineeName
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TrainerController] Get trainer trainings list with optional filters: {}",
                TransactionContext.getTransactionId(), credentials.username());
        basicAuthParser.ensureSameUser(username, credentials);

        TrainerFilter trainerFilter = new TrainerFilter(from, to, traineeName);
        List<Training> trainings = trainingService.findTrainerTrainings(username, credentials.password(), trainerFilter);

        return trainings.stream()
                .map(training -> trainingToTrainingResponseMapper.mapTrainingToTrainingResponse(training, training.getTraineeName())).toList();
    }

    @PatchMapping("/{username}/activation")
    @ApiOperation("Activate or de-activate trainer (users required, non-idempotent)")
    public ResponseEntity<Void> changeActivation(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ChangeActiveStatusRequest request
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TrainerController] Activate or de-activate trainer: {}",
                TransactionContext.getTransactionId(), credentials.username());
        basicAuthParser.ensureSameUser(username, credentials);

        if (Boolean.TRUE.equals(request.getActive())) {
            trainerService.activate(username, credentials.password());
        } else {
            trainerService.deactivate(username, credentials.password());
        }

        return ResponseEntity.ok().build();
    }
}
