package com.example.gymyou.service.training;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.TrainingRepository;
import com.example.gymyou.service.users.UserAuthenticationService;
import com.example.gymyou.service.mappers.TrainingEntityToTrainingMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrainingServiceImpl implements TrainingService {
    private final UserAuthenticationService userAuthenticationService;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingRepository trainingRepository;
    private final TrainingEntityToTrainingMapper trainingEntityToTrainingMapper;

    @Override
    @Transactional
    public Training create(String username, String password, String traineeUsername, String trainerUsername,
                           String trainingName, LocalDate trainingDate, TrainingTypeName trainingType,
                           Integer trainingDurationMinutes) {
        userAuthenticationService.authenticateUser(username, password);
        log.info("Creating training '{}' for trainee={} trainer={}", trainingName, traineeUsername, trainerUsername);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(() -> {
                    log.info("Trainee not found for creating training: {}", traineeUsername);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for creating training: %s", traineeUsername));
                });

        TrainerEntity trainerEntity = trainerRepository.findByUsername(trainerUsername)
                .orElseThrow(() -> {
                    log.info("Trainer not found for creating training: {}", trainerUsername);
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

        return trainingEntityToTrainingMapper.mapTrainingEntityToTraining(trainingRepository.save(trainingEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> findTraineeTrainings(String traineeUsername, String password, TraineeFilter traineeFilter) {
        userAuthenticationService.authenticateUser(traineeUsername, password);
        log.info("Fetching trainings for trainee={}", traineeUsername);

        TraineeFilter filter = (traineeFilter == null) ? TraineeFilter.empty() : traineeFilter;

        return trainingRepository
                .findTraineeTrainings(
                        traineeUsername,
                        filter.fromDate(),
                        filter.toDate(),
                        filter.trainerName(),
                        filter.trainingType()
                )
                .stream()
                .map(trainingEntityToTrainingMapper::mapTrainingEntityToTraining)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> findTrainerTrainings(String trainerUsername, String password, TrainerFilter trainerFilter) {
        userAuthenticationService.authenticateUser(trainerUsername, password);
        log.info("Fetching trainings for trainer={}", trainerUsername);

        TrainerFilter filter = (trainerFilter == null) ? TrainerFilter.empty() : trainerFilter;

        return trainingRepository
                .findTrainerTrainings(
                        trainerUsername,
                        filter.fromDate(),
                        filter.toDate(),
                        filter.traineeName()
                )
                .stream()
                .map(trainingEntityToTrainingMapper::mapTrainingEntityToTraining)
                .toList();
    }
}
