package com.example.gymyou.cucumber.factory;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.model.TrainingTypeName;

import java.time.LocalDate;

public final class TrainingFactory {

    private TrainingFactory() {
    }

    public static TrainingEntity create(
            TraineeEntity trainee,
            TrainerEntity trainer,
            String trainingName,
            LocalDate trainingDate,
            TrainingTypeName trainingType,
            int durationMinutes
    ) {

        TrainingEntity training = new TrainingEntity();

        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingName(trainingName);
        training.setTrainingDate(trainingDate);
        training.setTrainingType(trainingType);
        training.setTrainingDuration(durationMinutes);

        return training;
    }
}