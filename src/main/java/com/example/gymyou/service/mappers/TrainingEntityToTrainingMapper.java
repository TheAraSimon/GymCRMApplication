package com.example.gymyou.service.mappers;

import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.model.Training;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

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
        return training;
    }
}
