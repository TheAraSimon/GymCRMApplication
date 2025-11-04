package com.example.gymyou.facade;

import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.TraineeService;
import com.example.gymyou.service.TrainerService;
import com.example.gymyou.service.TrainingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class GymFacade {

    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    // Trainee

    public Trainee createTrainee(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        return traineeService.create(firstName, lastName, dateOfBirth, address);
    }

    public Trainee updateTrainee(String username, String firstName, String lastName,
                                 LocalDate dateOfBirth, String address, Boolean isActive) {
        return traineeService.update(username, firstName, lastName, dateOfBirth, address, isActive);
    }

    public Trainee selectTrainee(String username) {
        return traineeService.select(username);
    }

    public void deleteTrainee(String username) {
        traineeService.delete(username);
    }

    // Trainer

    public Trainer createTrainer(String firstName, String lastName, TrainingTypeName specialization) {
        return trainerService.create(firstName, lastName, specialization);
    }

    public Trainer updateTrainer(String username, String firstName, String lastName,
                                 TrainingTypeName specialization, Boolean isActive) {
        return trainerService.update(username, firstName, lastName, specialization, isActive);
    }

    public Trainer selectTrainer(String username) {
        return trainerService.select(username);
    }

    // Training

    public Training createTraining(String traineeUsername, String trainerUsername, String trainingName,
                                   LocalDate trainingDate, TrainingTypeName trainingType, Integer trainingDurationMinutes) {
        return trainingService.create(traineeUsername, trainerUsername, trainingName,
                trainingDate, trainingType, trainingDurationMinutes);
    }

    public Training selectTraining(Long id) {
        return trainingService.select(id);
    }
}
