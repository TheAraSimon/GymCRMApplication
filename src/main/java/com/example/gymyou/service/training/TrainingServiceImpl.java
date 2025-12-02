package com.example.gymyou.service.training;

import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.auth.UserAuthenticationService;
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
    private final TrainingServiceWithoutPassword trainingServiceWithoutPassword;
    private final UserAuthenticationService userAuthenticationService;

    @Override
    @Transactional
    public Training create(String username, String password, String traineeUsername, String trainerUsername,
                           String trainingName, LocalDate trainingDate, TrainingTypeName trainingType,
                           Integer trainingDurationMinutes) {
        userAuthenticationService.authenticateUser(username, password);
        return trainingServiceWithoutPassword.create(traineeUsername, trainerUsername, trainingName,
                trainingDate, trainingType, trainingDurationMinutes);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> findTraineeTrainings(String traineeUsername, String password, TraineeFilter traineeFilter) {
        userAuthenticationService.authenticateTrainee(traineeUsername, password);
        return trainingServiceWithoutPassword.findTraineeTrainings(traineeUsername, traineeFilter);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Training> findTrainerTrainings(String trainerUsername, String password, TrainerFilter trainerFilter) {
        userAuthenticationService.authenticateTrainer(trainerUsername, password);
        return trainingServiceWithoutPassword.findTrainerTrainings(trainerUsername, trainerFilter);
    }

    @Override
    public List<TrainingTypeName> getTrainingTypes(String username, String password) {
        userAuthenticationService.authenticateTrainer(username, password);
        return trainingServiceWithoutPassword.getTrainingTypes();
    }
}
