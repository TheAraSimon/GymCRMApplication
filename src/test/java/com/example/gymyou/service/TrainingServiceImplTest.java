package com.example.gymyou.service;

import com.example.gymyou.exception.*;
import com.example.gymyou.model.*;
import com.example.gymyou.repository.*;
import com.example.gymyou.service.impl.TrainingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TrainingServiceImplTest {
    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;
    private TrainingRepository trainingRepository;
    private TrainingServiceImpl service;

    @BeforeEach
    void setUp() {
        traineeRepository = mock(TraineeRepository.class);
        trainerRepository = mock(TrainerRepository.class);
        trainingRepository = mock(TrainingRepository.class);
        service = new TrainingServiceImpl(traineeRepository, trainerRepository, trainingRepository);
    }

    private Trainee trainee(Long id, String username) {
        Trainee trainee = new Trainee();
        trainee.setId(id);
        trainee.setUsername(username);
        return trainee;
    }

    private Trainer trainer(Long id, String username) {
        Trainer trainer = new Trainer();
        trainer.setId(id);
        trainer.setUsername(username);
        return trainer;
    }

    @Test
    void givenValidInput_whenCreate_thenBuildSaveAndReturnTraining() {
        String traineeUsername = "Peter.Parker";
        String trainerUsername = "Alex.Ronaldo";
        String trainingName = "Cardio";
        LocalDate date = LocalDate.of(2025, 11, 15);
        TrainingTypeName typeName = TrainingTypeName.RESISTANCE;
        int duration = 60;

        when(traineeRepository.findByUsername(traineeUsername)).thenReturn(Optional.of(trainee(10L, traineeUsername)));
        when(trainerRepository.findByUsername(trainerUsername)).thenReturn(Optional.of(trainer(20L, trainerUsername)));
        when(trainingRepository.save(any(Training.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Training result = service.create(traineeUsername, trainerUsername, trainingName, date, typeName, duration);

        verify(trainingRepository).save(argThat(training -> {
            assertEquals(10L, training.getTraineeId());
            assertEquals(20L, training.getTrainerId());
            assertEquals(trainingName, training.getTrainingName());
            assertEquals(date, training.getTrainingDate());
            assertEquals(typeName, training.getTrainingType());
            assertEquals(duration, training.getTrainingDurationMinutes());
            return true;
        }));

        assertNotNull(result);
        assertEquals(10L, result.getTraineeId());
        assertEquals(20L, result.getTrainerId());
        assertEquals(trainingName, result.getTrainingName());
        assertEquals(date, result.getTrainingDate());
        assertEquals(typeName, result.getTrainingType());
        assertEquals(duration, result.getTrainingDurationMinutes());
    }

    @Test
    void givenMissingTrainee_whenCreate_thenThrowTraineeNotFound() {
        when(traineeRepository.findByUsername("missingTrainee")).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class, () ->
                service.create("missingTrainee", "trainer",
                        "name", LocalDate.now(), TrainingTypeName.YOGA, 30));

        verify(trainingRepository, never()).save(any());
        verify(trainerRepository, never()).findByUsername(anyString());
    }

    @Test
    void givenMissingTrainer_whenCreate_thenThrowTrainerNotFound() {
        when(traineeRepository.findByUsername("trainee")).thenReturn(Optional.of(trainee(10L, "trainee")));
        when(trainerRepository.findByUsername("missingTrainer")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class, () ->
                service.create("trainee", "missingTrainer",
                        "name", LocalDate.now(), TrainingTypeName.YOGA, 30));

        verify(trainingRepository, never()).save(any());
    }

    @Test
    void givenExistingTraining_whenSelectById_thenReturnTraining() {
        Training training = new Training();
        training.setId(100L);
        when(trainingRepository.findById(100L)).thenReturn(Optional.of(training));

        Training result = service.selectTrainingById(100L);
        assertSame(training, result);
    }

    @Test
    void givenMissingTraining_whenSelectById_thenThrowTrainingTypeNotFound() {
        when(trainingRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> service.selectTrainingById(404L));
    }

}
