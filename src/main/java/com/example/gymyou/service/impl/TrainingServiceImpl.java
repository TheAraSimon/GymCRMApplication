package com.example.gymyou.service.impl;

import com.example.gymyou.exception.*;
import com.example.gymyou.model.*;
import com.example.gymyou.repository.*;
import com.example.gymyou.service.TrainingService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
@AllArgsConstructor
public class TrainingServiceImpl implements TrainingService {

    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;
    private TrainingRepository trainingRepository;

    @Override
    public Training create(String traineeUsername, String trainerUsername, String trainingName,
                           LocalDate trainingDate, TrainingTypeName trainingType, Integer trainingDurationMinutes) {
        log.info("Creating training {}", trainingName);

        Training training = new Training();

        Trainee trainee = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(() -> {
                    log.info("Trainee not found for creating training: {}", traineeUsername);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for creating training: %s", traineeUsername));
                });
        training.setTraineeId(trainee.getId());

        Trainer trainer = trainerRepository.findByUsername(trainerUsername)
                .orElseThrow(() -> {
                    log.info("Trainer not found for creating training: {}", trainerUsername);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for creating training: %s", trainerUsername));
                });
        training.setTrainerId(trainer.getId());

        training.setTrainingName(trainingName);
        training.setTrainingDate(trainingDate);
        training.setTrainingType(trainingType);
        training.setTrainingDurationMinutes(trainingDurationMinutes);
        return trainingRepository.save(training);
    }

    @Override
    public Training selectTrainingById(Long id) {
        log.info("Selecting training {}", id);
        return trainingRepository.findById(id)
                .orElseThrow(() -> {
                    log.info("Training not found for select: {}", id);
                    return new TrainingNotFoundException(String.format("Training not found for select: %s", id));
                });
    }
}
