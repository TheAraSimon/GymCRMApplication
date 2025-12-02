package com.example.gymyou.service.training;

import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;

import java.time.LocalDate;
import java.util.List;

public interface TrainingService {
    Training create(String username, String password, String traineeUsername, String trainerUsername,
                    String trainingName, LocalDate trainingDate, TrainingTypeName trainingType,
                    Integer trainingDurationMinutes);

    List<Training> findTraineeTrainings(String traineeUsername, String password, TraineeFilter traineeFilter);

    List<Training> findTrainerTrainings(String trainerUsername, String password, TrainerFilter trainerFilter);

    List<TrainingTypeName> getTrainingTypes(String username, String password);
}
