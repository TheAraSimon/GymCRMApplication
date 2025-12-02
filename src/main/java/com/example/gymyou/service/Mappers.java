package com.example.gymyou.service;

import com.example.gymyou.dto.trainee.TraineeProfileSummaryResponse;
import com.example.gymyou.dto.trainer.TrainerProfileSummaryResponse;
import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.Training;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@NoArgsConstructor
@Service
public class Mappers {

    public Trainer mapTrainerEntityToTrainer(TrainerEntity trainerEntity) {
        Trainer trainer = new Trainer();
        trainer.setFirstName(trainerEntity.getFirstName());
        trainer.setLastName(trainerEntity.getLastName());
        trainer.setUsername(trainerEntity.getUsername());
        trainer.setPassword(trainerEntity.getPassword());
        trainer.setActive(trainerEntity.isActive());
        trainer.setSpecialization(trainerEntity.getSpecialization());
        return trainer;
    }

    public Trainee mapTraineeEntityToTrainee(TraineeEntity traineeEntity) {
        Trainee trainee = new Trainee();
        trainee.setFirstName(traineeEntity.getFirstName());
        trainee.setLastName(traineeEntity.getLastName());
        trainee.setUsername(traineeEntity.getUsername());
        trainee.setPassword(traineeEntity.getPassword());
        trainee.setActive(traineeEntity.isActive());
        trainee.setDateOfBirth(traineeEntity.getDateOfBirth());
        trainee.setAddress(traineeEntity.getAddress());
        return trainee;
    }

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
                    String fullName = trainerEntity.getFirstName() + " " + trainerEntity.getLastName();
                    training.setTrainerName(fullName);
                });

        TraineeEntity traineeEntity = trainingEntity.getTrainee();

        Optional.ofNullable(traineeEntity)
                .ifPresent(trainee -> {
                    String fullName = traineeEntity.getFirstName() + " " + traineeEntity.getLastName();
                    training.setTraineeName(fullName);
                });

        return training;
    }

    public TrainerProfileSummaryResponse mapTrainerToTrainerProfileSummaryResponse(Trainer trainer) {
        TrainerProfileSummaryResponse trainerProfileSummaryResponse = new TrainerProfileSummaryResponse();
        trainerProfileSummaryResponse.setUsername(trainer.getUsername());
        trainerProfileSummaryResponse.setFirstName(trainer.getFirstName());
        trainerProfileSummaryResponse.setLastName(trainer.getLastName());
        trainerProfileSummaryResponse.setSpecialization(trainer.getSpecialization());
        return trainerProfileSummaryResponse;
    }

    public TraineeProfileSummaryResponse mapTraineeToTraineeProfileSummaryResponse(Trainee trainee) {
        TraineeProfileSummaryResponse traineeProfileSummaryResponse = new TraineeProfileSummaryResponse();
        traineeProfileSummaryResponse.setUsername(trainee.getUsername());
        traineeProfileSummaryResponse.setFirstName(trainee.getFirstName());
        traineeProfileSummaryResponse.setLastName(trainee.getLastName());
        return traineeProfileSummaryResponse;
    }
}
