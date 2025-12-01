//package com.example.gymyou.service;
//
//import com.example.gymyou.entity.TraineeEntity;
//import com.example.gymyou.entity.TrainerEntity;
//import com.example.gymyou.entity.TrainingEntity;
//import com.example.gymyou.model.Trainee;
//import com.example.gymyou.model.Trainer;
//import com.example.gymyou.model.Training;
//import com.example.gymyou.model.TrainingTypeName;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.time.LocalDate;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class MappersTest {
//    private Mappers mappers;
//
//    @BeforeEach
//    void setUp() {
//        mappers = new Mappers();
//    }
//
//    private TrainerEntity trainerEntity() {
//        TrainerEntity trainerEntity = new TrainerEntity();
//        trainerEntity.setId(10L);
//        trainerEntity.setFirstName("Alex");
//        trainerEntity.setLastName("Ronaldo");
//        trainerEntity.setUsername("Alex.Ronaldo");
//        trainerEntity.setActive(true);
//        trainerEntity.setSpecialization(TrainingTypeName.FITNESS);
//        return trainerEntity;
//    }
//
//    private TraineeEntity traineeEntity() {
//        TraineeEntity traineeEntity = new TraineeEntity();
//        traineeEntity.setId(20L);
//        traineeEntity.setFirstName("Peter");
//        traineeEntity.setLastName("Parker");
//        traineeEntity.setUsername("Peter.Parker");
//        traineeEntity.setActive(false);
//        traineeEntity.setDateOfBirth(LocalDate.of(2000, 1, 2));
//        traineeEntity.setAddress("NYC");
//        return traineeEntity;
//    }
//
//    private TrainingEntity trainingEntity(TraineeEntity trainee, TrainerEntity trainer) {
//        TrainingEntity trainingEntity = new TrainingEntity();
//        trainingEntity.setId(100L);
//        trainingEntity.setTrainee(trainee);
//        trainingEntity.setTrainer(trainer);
//        trainingEntity.setTrainingName("Evening Cardio");
//        trainingEntity.setTrainingType(TrainingTypeName.STRETCHING);
//        trainingEntity.setTrainingDate(LocalDate.of(2024, 5, 10));
//        trainingEntity.setTrainingDuration(45);
//        return trainingEntity;
//    }
//
//    @Test
//    void givenTrainerEntity_whenMapTrainerEntityToTrainer_thenFieldsAreCopied() {
//        TrainerEntity trainerEntity = trainerEntity();
//
//        Trainer result = mappers.mapTrainerEntityToTrainer(trainerEntity);
//
//        assertNotNull(result);
//        assertEquals(trainerEntity.getFirstName(), result.getFirstName());
//        assertEquals(trainerEntity.getLastName(), result.getLastName());
//        assertEquals(trainerEntity.getUsername(), result.getUsername());
//        assertEquals(trainerEntity.isActive(), result.isActive());
//        assertEquals(trainerEntity.getSpecialization(), result.getSpecialization());
//    }
//
//    @Test
//    void givenTraineeEntity_whenMapTraineeEntityToTrainee_thenFieldsAreCopied() {
//        TraineeEntity traineeEntity = traineeEntity();
//
//        Trainee result = mappers.mapTraineeEntityToTrainee(traineeEntity);
//
//        assertNotNull(result);
//        assertEquals(traineeEntity.getFirstName(), result.getFirstName());
//        assertEquals(traineeEntity.getLastName(), result.getLastName());
//        assertEquals(traineeEntity.getUsername(), result.getUsername());
//        assertEquals(traineeEntity.isActive(), result.isActive());
//        assertEquals(traineeEntity.getDateOfBirth(), result.getDateOfBirth());
//        assertEquals(traineeEntity.getAddress(), result.getAddress());
//    }
//
//    @Test
//    void givenTrainingEntity_whenMapTrainingEntityToTraining_thenFieldsAndIdsAreCopied() {
//        TraineeEntity traineeEntity = traineeEntity();
//        TrainerEntity trainerEntity = trainerEntity();
//        TrainingEntity trainingEntity = trainingEntity(traineeEntity, trainerEntity);
//
//        Training result = mappers.mapTrainingEntityToTraining(trainingEntity);
//
//        assertNotNull(result);
//        assertEquals(trainingEntity.getTrainingName(), result.getTrainingName());
//        assertEquals(trainingEntity.getTrainingType(), result.getTrainingType());
//        assertEquals(trainingEntity.getTrainingDate(), result.getTrainingDate());
//        assertEquals(trainingEntity.getTrainingDuration(), result.getTrainingDurationMinutes());
//        assertEquals(traineeEntity.getId(), result.getTraineeId());
//        assertEquals(trainerEntity.getId(), result.getTrainerId());
//    }
//}
