package com.example.gymyou.service.training;

import com.example.gymyou.client.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;

import java.time.LocalDate;
import java.util.List;

public interface TrainingService {
    Training create(String traineeUsername, String trainerUsername,
                    String trainingName, LocalDate trainingDate, TrainingTypeName trainingType,
                    Integer trainingDurationMinutes);

    void delete(Long id);

    List<Training> findTraineeTrainings(String traineeUsername, TraineeFilter traineeFilter);

    List<Training> findTrainerTrainings(String trainerUsername, TrainerFilter trainerFilter);

    List<TrainingTypeName> getTrainingTypes();

    MonthlyWorkloadResponse getTrainerMonthlySummary(String username);
}
