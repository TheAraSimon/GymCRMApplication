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
    private UserRepository userRepository;
    private TrainingTypeRepository trainingTypeRepository;
    private TrainingRepository trainingRepository;


    @Override
    public Training create(String traineeUsername, String trainerUsername, String trainingName,
                           LocalDate trainingDate, TrainingTypeName trainingType, Integer trainingDurationMinutes) {
        log.info("Creating training {}", trainingName);

        Training training = new Training();

        User traineeUser = userRepository.findByUsername(traineeUsername).orElse(null);
        if (traineeUser == null) {
            log.info("Trainee not found for creating training: {}", traineeUsername);
            throw new UserNotFoundException("Trainee not found for creating training: " + traineeUsername);
        }
        Trainee trainee = traineeRepository.findByUserId(traineeUser.getId()).orElse(null);
        if (trainee == null) {
            log.info("Trainee not found for creating training: {}", traineeUsername);
            throw new TraineeNotFoundException("Trainee not found for creating training: " + traineeUsername);
        }
        training.setTraineeId(trainee.getId());

        User trainerUser = userRepository.findByUsername(trainerUsername).orElse(null);
        if (trainerUser == null) {
            log.info("Trainer not found for creating training: {}", trainerUsername);
            throw new UserNotFoundException("Trainer not found for creating training: " + trainerUsername);
        }
        Trainer trainer = trainerRepository.findByUserId(trainerUser.getId()).orElse(null);
        if (trainer == null) {
            log.info("Trainer not found for creating training: {}", trainerUsername);
            throw new TrainerNotFoundException("Trainer not found for creating training: " + trainerUsername);
        }
        training.setTrainerId(trainer.getId());

        training.setTrainingName(trainingName);
        training.setTrainingDate(trainingDate);

        TrainingType trainingTypeToSet = trainingTypeRepository.findByName(trainingType).orElseThrow(() -> {
            log.info("TrainingType not found for creating training: {}", trainingType);
            return new TrainingTypeNotFoundException("TrainingType not found for creating training: " + trainingType);
        });
        training.setTrainingTypeId(trainingTypeToSet.getId());

        training.setTrainingDurationMinutes(trainingDurationMinutes);
        return trainingRepository.save(training);
    }

    @Override
    public Training select(Long id) {
        log.info("Selecting training {}", id);
        Training training = trainingRepository.findById(id).orElse(null);
        if (training == null) {
            log.info("Training not found for select: {}", id);
            throw new TrainingNotFoundException("Training not found for select: " + id);
        }
        return training;
    }
}
