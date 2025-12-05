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
import com.example.gymyou.service.mappers.TrainerToTrainerProfileSummaryResponseMapper;
import com.example.gymyou.service.users.BasicAuthParser;
import com.example.gymyou.service.users.Credentials;
import com.example.gymyou.service.trainee.TraineeService;
import com.example.gymyou.service.training.TraineeFilter;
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
@RequestMapping("/api/trainees")
@Api(tags = "Trainees")
@Slf4j
public class TraineeController {

    private final TraineeService traineeService;
    private final TrainingService trainingService;
    private final BasicAuthParser basicAuthParser;
    private final TrainerToTrainerProfileSummaryResponseMapper trainerToTrainerProfileSummaryResponseMapper;

    @PostMapping("/registration")
    @ApiOperation("Register new trainee")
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
    @ApiOperation("Get trainee profile by username (users required)")
    public TraineeProfileResponse getTraineeProfile(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TraineeController] Get trainee profile by username: {}",
                TransactionContext.getTransactionId(), credentials.username());
        basicAuthParser.ensureSameUser(username, credentials);

        Trainee trainee = traineeService.getTraineeByUsername(username, credentials.password());
        Set<Trainer> trainers = traineeService.getTraineesTrainersList(username, credentials.password());

        Set<TrainerProfileSummaryResponse> trainerProfileSummaryResponseSet = trainers.stream()
                .map(trainerToTrainerProfileSummaryResponseMapper::mapTrainerToTrainerProfileSummaryResponse)
                .collect(Collectors.toSet());

        TraineeProfileResponse traineeProfileResponse = new TraineeProfileResponse();
        traineeProfileResponse.setFirstName(trainee.getFirstName());
        traineeProfileResponse.setLastName(trainee.getLastName());
        traineeProfileResponse.setDateOfBirth(trainee.getDateOfBirth());
        traineeProfileResponse.setAddress(trainee.getAddress());
        traineeProfileResponse.setActive(trainee.isActive());
        traineeProfileResponse.setTrainers(trainerProfileSummaryResponseSet);

        return traineeProfileResponse;
    }

    @PutMapping("/{username}")
    @ApiOperation("Update trainee profile by username (users required)")
    public TraineeProfileResponse updateTraineeProfile(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody TraineeUpdateRequest traineeUpdateRequest
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TraineeController] Update trainee profile by username: {}",
                TransactionContext.getTransactionId(), credentials.username());
        basicAuthParser.ensureSameUser(username, credentials);

        Trainee trainee = traineeService.update(
                username,
                credentials.password(),
                traineeUpdateRequest.getDateOfBirth(),
                traineeUpdateRequest.getAddress(),
                traineeUpdateRequest.getActive()
        );

        Set<Trainer> trainers = traineeService.getTraineesTrainersList(username, credentials.password());

        Set<TrainerProfileSummaryResponse> trainerProfileSummaryResponseSet = trainers.stream()
                .map(trainerToTrainerProfileSummaryResponseMapper::mapTrainerToTrainerProfileSummaryResponse)
                .collect(Collectors.toSet());

        TraineeProfileResponse traineeProfileResponse = new TraineeProfileResponse();
        traineeProfileResponse.setUsername(username);
        traineeProfileResponse.setFirstName(trainee.getFirstName());
        traineeProfileResponse.setLastName(trainee.getLastName());
        traineeProfileResponse.setDateOfBirth(trainee.getDateOfBirth());
        traineeProfileResponse.setAddress(trainee.getAddress());
        traineeProfileResponse.setActive(trainee.isActive());
        traineeProfileResponse.setTrainers(trainerProfileSummaryResponseSet);

        return traineeProfileResponse;
    }

    @DeleteMapping("/{username}")
    @ApiOperation("Delete trainee profile by username (users required)")
    public ResponseEntity<Void> deleteTrainee(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TraineeController] Delete trainee profile by username: {}",
                TransactionContext.getTransactionId(), credentials.username());
        basicAuthParser.ensureSameUser(username, credentials);

        traineeService.deleteByUsername(username, credentials.password());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}/trainers/not-assigned")
    @ApiOperation("Get list of active trainers not assigned to specified trainee (users required)")
    public List<TrainerProfileSummaryResponse> getNotAssignedTrainers(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TraineeController] Get list of active trainers not assigned to specified trainee: {}",
                TransactionContext.getTransactionId(), credentials.username());
        basicAuthParser.ensureSameUser(username, credentials);

        List<Trainer> trainers = traineeService.findNotAssignedTrainersToTrainee(username, credentials.password());
        return trainers.stream()
                .map(trainerToTrainerProfileSummaryResponseMapper::mapTrainerToTrainerProfileSummaryResponse)
                .toList();
    }

    @PutMapping("/{username}/trainers")
    @ApiOperation("Update trainee's trainers list (users required)")
    public UpdateTraineeTrainersResponse updateTraineeTrainers(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody UpdateTraineeTrainersRequest updateTraineeTrainersRequest
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TraineeController] Update trainee's trainers list: {}",
                TransactionContext.getTransactionId(), credentials.username());
        basicAuthParser.ensureSameUser(username, credentials);

        traineeService.updateTrainersOfTrainee(username, credentials.password(),
                updateTraineeTrainersRequest.getTrainerUsernames());

        Set<Trainer> trainers = traineeService.getTraineesTrainersList(username, credentials.password());

        Set<TrainerProfileSummaryResponse> trainerProfileSummaryResponseSet = trainers.stream()
                .map(trainerToTrainerProfileSummaryResponseMapper::mapTrainerToTrainerProfileSummaryResponse)
                .collect(Collectors.toSet());

        return new UpdateTraineeTrainersResponse(trainerProfileSummaryResponseSet);
    }

    @GetMapping("/{username}/trainings")
    @ApiOperation("Get trainee trainings list with optional filters (users required)")
    public List<TrainingResponse> getTraineeTrainings(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization,
            @RequestParam(name = "from", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(name = "trainerName", required = false) String trainerName,
            @RequestParam(name = "trainingType", required = false) TrainingTypeName trainingType
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TraineeController] Get trainee trainings list with optional filters: {}",
                TransactionContext.getTransactionId(), credentials.username());
        basicAuthParser.ensureSameUser(username, credentials);

        TraineeFilter traineeFilter = new TraineeFilter(from, to, trainerName, trainingType);

        List<Training> trainings = trainingService.findTraineeTrainings(username, credentials.password(), traineeFilter);

        return trainings.stream()
                .map(training -> {
                    TrainingResponse trainingResponse = new TrainingResponse();
                    trainingResponse.setTrainingName(training.getTrainingName());
                    trainingResponse.setTrainingDate(training.getTrainingDate());
                    trainingResponse.setTrainingType(training.getTrainingType());
                    trainingResponse.setTrainingDurationMinutes(training.getTrainingDurationMinutes());
                    trainingResponse.setCounterpartyName(training.getTrainerName());
                    return trainingResponse;
                }).toList();
    }

    @PatchMapping("/{username}/activation")
    @ApiOperation("Activate or de-activate trainee (users required, non-idempotent)")
    public ResponseEntity<Void> changeActivation(
            @PathVariable("username") String username,
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ChangeActiveStatusRequest request
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [TraineeController] Activate or de-activate trainee: {}",
                TransactionContext.getTransactionId(), credentials.username());
        basicAuthParser.ensureSameUser(username, credentials);

        if (Boolean.TRUE.equals(request.getActive())) {
            traineeService.activate(username, credentials.password());
        } else {
            traineeService.deactivate(username, credentials.password());
        }

        return ResponseEntity.ok().build();
    }
}
