package com.example.gymyou.service.training;

import com.example.gymyou.client.messaging.WorkloadEventPublisher;
import com.example.gymyou.client.messaging.WorkloadEventMessage;
import com.example.gymyou.client.trainerworkloadservice.TrainerWorkloadServiceClientAdapter;
import com.example.gymyou.client.trainerworkloadservice.dto.ActionType;
import com.example.gymyou.client.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.exception.TrainingNotFoundException;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.TrainingRepository;
import com.example.gymyou.service.mappers.training.TrainingEntityToTrainingMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrainingServiceImpl implements TrainingService {
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingRepository trainingRepository;
    private final TrainingEntityToTrainingMapper trainingEntityToTrainingMapper;
    private final TrainerWorkloadServiceClientAdapter trainerWorkloadServiceClientAdapter;
    private final WorkloadEventPublisher workloadEventPublisher;

    @Override
    @Transactional
    public Training create(String traineeUsername, String trainerUsername,
                           String trainingName, LocalDate trainingDate, TrainingTypeName trainingType,
                           Integer trainingDurationMinutes) {
        log.info("txId={} [TrainingService] Creating training '{}' for trainee={} trainer={}",
                TransactionContext.getTransactionId(), trainingName, traineeUsername, trainerUsername);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(() -> {
                    log.info("txId={} [TrainingService] Trainee not found for creating training: {}",
                            TransactionContext.getTransactionId(), traineeUsername);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for creating training: %s", traineeUsername));
                });

        TrainerEntity trainerEntity = trainerRepository.findByUsername(trainerUsername)
                .orElseThrow(() -> {
                    log.info("txId={} [TrainingService] Trainer not found for creating training: {}",
                            TransactionContext.getTransactionId(), trainerUsername);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for creating training: %s", trainerUsername));
                });

        TrainingEntity trainingEntity = new TrainingEntity();
        trainingEntity.setTrainee(traineeEntity);
        trainingEntity.setTrainer(trainerEntity);
        trainingEntity.setTrainingName(trainingName);
        trainingEntity.setTrainingDate(trainingDate);
        trainingEntity.setTrainingType(trainingType);
        trainingEntity.setTrainingDuration(trainingDurationMinutes);

        TrainingEntity savedTrainingEntity = trainingRepository.save(trainingEntity);

        workloadEventPublisher.publish(new WorkloadEventMessage(
                        trainerUsername,
                        trainerEntity.getFirstName(),
                        trainerEntity.getLastName(),
                        trainerEntity.isActive(),
                        trainingDate,
                        trainingDurationMinutes,
                        ActionType.ADD
                ), UUID.randomUUID().toString(),
                Instant.now().toString(),
                TransactionContext.getOrCreateTransactionId());

        return trainingEntityToTrainingMapper.mapTrainingEntityToTraining(savedTrainingEntity);
    }

    @Override
    public void delete(Long id) {
        TrainingEntity trainingEntity = trainingRepository.findById(id)
                .orElseThrow(() -> {
                    log.info("txId={} [TrainingService] Training not found for deleting training: {}",
                            TransactionContext.getTransactionId(), id);
                    return new TrainingNotFoundException(
                            String.format("Training not found for deleting training: %s", id));
                });

        workloadEventPublisher.publish(new WorkloadEventMessage(
                        trainingEntity.getTrainer().getUsername(),
                        trainingEntity.getTrainer().getFirstName(),
                        trainingEntity.getTrainer().getLastName(),
                        trainingEntity.getTrainer().isActive(),
                        trainingEntity.getTrainingDate(),
                        trainingEntity.getTrainingDuration(),
                        ActionType.DELETE
                ), UUID.randomUUID().toString(),
                Instant.now().toString(),
                TransactionContext.getOrCreateTransactionId());

        log.info("txId={} [TrainingService] Deleting training '{}' for trainee={} trainer={}",
                TransactionContext.getTransactionId(), trainingEntity.getTrainingName(),
                trainingEntity.getTrainee().getUsername(), trainingEntity.getTrainer().getUsername());

        trainingRepository.delete(trainingEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> findTraineeTrainings(String traineeUsername, TraineeFilter traineeFilter) {
        log.info("txId={} [TrainingService] Fetching trainings for trainee={}",
                TransactionContext.getTransactionId(), traineeUsername);

        TraineeFilter filter = (traineeFilter == null) ? TraineeFilter.empty() : traineeFilter;

        String trainerNamePattern = filter.trainerName();
        if (trainerNamePattern != null && !trainerNamePattern.isBlank()) {
            trainerNamePattern = "%".concat(trainerNamePattern).concat("%");
        } else {
            trainerNamePattern = null;
        }

        return trainingRepository
                .findTraineeTrainings(
                        traineeUsername,
                        filter.fromDate(),
                        filter.toDate(),
                        trainerNamePattern,
                        filter.trainingType()
                )
                .stream()
                .map(trainingEntityToTrainingMapper::mapTrainingEntityToTraining)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> findTrainerTrainings(String trainerUsername, TrainerFilter trainerFilter) {
        log.info("txId={} [TrainingService] Fetching trainings for trainer={}",
                TransactionContext.getTransactionId(), trainerUsername);

        TrainerFilter filter = (trainerFilter == null) ? TrainerFilter.empty() : trainerFilter;

        String traineeNamePattern = filter.traineeName();
        if (traineeNamePattern != null && !traineeNamePattern.isBlank()) {
            traineeNamePattern = "%".concat(traineeNamePattern).concat("%");
        } else {
            traineeNamePattern = null;
        }

        return trainingRepository
                .findTrainerTrainings(
                        trainerUsername,
                        filter.fromDate(),
                        filter.toDate(),
                        traineeNamePattern
                )
                .stream()
                .map(trainingEntityToTrainingMapper::mapTrainingEntityToTraining)
                .toList();
    }

    @Override
    public List<TrainingTypeName> getTrainingTypes() {
        return Arrays.stream(TrainingTypeName.values()).toList();
    }

    @Override
    public MonthlyWorkloadResponse getTrainerMonthlySummary(String username) {
        log.info("txId={} [TrainingService] Fetching monthly workload summary for trainer={}",
                TransactionContext.getTransactionId(), username);
        return trainerWorkloadServiceClientAdapter.getSummary(username);
    }
}
