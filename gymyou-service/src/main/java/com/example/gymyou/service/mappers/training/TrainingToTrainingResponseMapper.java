package com.example.gymyou.service.mappers.training;

import com.example.gymyou.dto.training.TrainingResponse;
import com.example.gymyou.model.Training;

import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

@NoArgsConstructor
@Service
public class TrainingToTrainingResponseMapper {
    public TrainingResponse mapTrainingToTrainingResponse(
            Training training, String counterpartyName
    ) {
        TrainingResponse trainingResponse = new TrainingResponse();
        trainingResponse.setTrainingName(training.getTrainingName());
        trainingResponse.setTrainingDate(training.getTrainingDate());
        trainingResponse.setTrainingType(training.getTrainingType());
        trainingResponse.setTrainingDurationMinutes(training.getTrainingDurationMinutes());
        trainingResponse.setCounterpartyName(counterpartyName);
        return trainingResponse;
    }
}
