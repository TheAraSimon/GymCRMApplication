package com.example.gymyou.service.mappers.training;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.model.Training;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@NoArgsConstructor
@Service
public class TrainingEntityToTrainingMapper {
    public Training mapTrainingEntityToTraining(TrainingEntity trainingEntity) {
        Training training = new Training();
        training.setTrainingName(trainingEntity.getTrainingName());
        training.setTrainingType(trainingEntity.getTrainingType());
        training.setTrainingDate(trainingEntity.getTrainingDate());
        training.setTrainingDurationMinutes(trainingEntity.getTrainingDuration());
        training.setTraineeId(trainingEntity.getTrainee().getId());
        training.setTrainerId(trainingEntity.getTrainer().getId());

        TrainerEntity trainerEntity = trainingEntity.getTrainer();


        Optional.ofNullable(trainerEntity)
                .ifPresent(trainer -> {
                    String fullName = String.join(" ", trainerEntity.getFirstName(), trainerEntity.getLastName());
                    training.setTrainerName(fullName);
                });

        TraineeEntity traineeEntity = trainingEntity.getTrainee();

        Optional.ofNullable(traineeEntity)
                .ifPresent(trainee -> {
                    String fullName = String.join(" ", traineeEntity.getFirstName(), traineeEntity.getLastName());
                    training.setTraineeName(fullName);
                });

        return training;
    }
}
