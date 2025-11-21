package com.example.gymyou.service;

import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;

import java.time.LocalDate;

public interface TrainingService {
    Training create(String traineeUsername, String trainerUsername, String trainingName,
                    LocalDate trainingDate, TrainingTypeName trainingType, Integer trainingDurationMinutes);

    Training selectTrainingById(Long id);
}
