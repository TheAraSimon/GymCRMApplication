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
    private UserRepository userRepository;
    private TrainingTypeRepository trainingTypeRepository;
    private TrainingRepository trainingRepository;

    private TrainingServiceImpl service;

    @BeforeEach
    void setUp() {
        traineeRepository = mock(TraineeRepository.class);
        trainerRepository = mock(TrainerRepository.class);
        userRepository = mock(UserRepository.class);
        trainingTypeRepository = mock(TrainingTypeRepository.class);
        trainingRepository = mock(TrainingRepository.class);

        service = new TrainingServiceImpl(
                traineeRepository,
                trainerRepository,
                userRepository,
                trainingTypeRepository,
                trainingRepository
        );
    }
    
    private User user(Long id, String username) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setActive(true);
        return user;
    }

    private Trainee trainee(Long id, Long userId) {
        Trainee trainee = new Trainee();
        trainee.setId(id);
        trainee.setUserId(userId);
        return trainee;
    }

    private Trainer trainer(Long id, Long userId) {
        Trainer trainer = new Trainer();
        trainer.setId(id);
        trainer.setUserId(userId);
        return trainer;
    }

    private TrainingType trainingType(Long id, TrainingTypeName name) {
        TrainingType trainingType = new TrainingType();
        trainingType.setId(id);
        trainingType.setTrainingTypeName(name);
        return trainingType;
    }

    @Test
    void create_buildsAndSavesTraining_whenAllEntitiesExist() {
        String traineeUsername = "Peter.Parker";
        String trainerUsername = "Alex.Ronaldo";
        String trainingName = "Cardio";
        LocalDate date = LocalDate.of(2025, 11, 15);
        TrainingTypeName typeName = TrainingTypeName.RESISTANCE;
        int duration = 60;

        when(userRepository.findByUsername(traineeUsername)).thenReturn(Optional.of(user(1L, traineeUsername)));
        when(traineeRepository.findByUserId(1L)).thenReturn(Optional.of(trainee(10L, 1L)));

        when(userRepository.findByUsername(trainerUsername)).thenReturn(Optional.of(user(2L, trainerUsername)));
        when(trainerRepository.findByUserId(2L)).thenReturn(Optional.of(trainer(20L, 2L)));

        when(trainingTypeRepository.findByName(typeName)).thenReturn(Optional.of(trainingType(7L, typeName)));

        when(trainingRepository.save(any(Training.class))).thenAnswer(inv -> inv.getArgument(0));

        Training result = service.create(traineeUsername, trainerUsername, trainingName, date, typeName, duration);

        verify(trainingRepository).save(argThat(training -> {
            assertEquals(10L, training.getTraineeId());
            assertEquals(20L, training.getTrainerId());
            assertEquals(trainingName, training.getTrainingName());
            assertEquals(date, training.getTrainingDate());
            assertEquals(7L, training.getTrainingTypeId());
            assertEquals(duration, training.getTrainingDurationMinutes());
            return true;
        }));

        assertNotNull(result);
        assertEquals(10L, result.getTraineeId());
        assertEquals(20L, result.getTrainerId());
        assertEquals(trainingName, result.getTrainingName());
        assertEquals(date, result.getTrainingDate());
        assertEquals(7L, result.getTrainingTypeId());
        assertEquals(duration, result.getTrainingDurationMinutes());
    }

    @Test
    void create_throwsUserNotFound_whenTraineeUserMissing() {
        when(userRepository.findByUsername("missingTrainee")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () ->
                service.create("missingTrainee", "trainer", "name", LocalDate.now(), TrainingTypeName.YOGA, 30));

        verify(trainingRepository, never()).save(any());
    }

    @Test
    void create_throwsTraineeNotFound_whenTraineeEntityMissing() {
        when(userRepository.findByUsername("trainee")).thenReturn(Optional.of(user(1L, "trainee")));
        when(traineeRepository.findByUserId(1L)).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class, () ->
                service.create("trainee", "trainer", "name", LocalDate.now(), TrainingTypeName.YOGA, 30));

        verify(trainingRepository, never()).save(any());
    }

    @Test
    void create_throwsUserNotFound_whenTrainerUserMissing() {
        when(userRepository.findByUsername("trainee")).thenReturn(Optional.of(user(1L, "trainee")));
        when(traineeRepository.findByUserId(1L)).thenReturn(Optional.of(trainee(10L, 1L)));
        when(userRepository.findByUsername("missingTrainer")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () ->
                service.create("trainee", "missingTrainer", "name", LocalDate.now(), TrainingTypeName.YOGA, 30));

        verify(trainingRepository, never()).save(any());
    }

    @Test
    void create_throwsTrainerNotFound_whenTrainerEntityMissing() {
        when(userRepository.findByUsername("trainee")).thenReturn(Optional.of(user(1L, "trainee")));
        when(traineeRepository.findByUserId(1L)).thenReturn(Optional.of(trainee(10L, 1L)));

        when(userRepository.findByUsername("trainer")).thenReturn(Optional.of(user(2L, "trainer")));
        when(trainerRepository.findByUserId(2L)).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class, () ->
                service.create("trainee", "trainer", "name", LocalDate.now(), TrainingTypeName.YOGA, 30));

        verify(trainingRepository, never()).save(any());
    }

    @Test
    void create_throwsTrainingTypeNotFound_whenTypeMissing() {
        when(userRepository.findByUsername("trainee")).thenReturn(Optional.of(user(1L, "trainee")));
        when(traineeRepository.findByUserId(1L)).thenReturn(Optional.of(trainee(10L, 1L)));

        when(userRepository.findByUsername("trainer")).thenReturn(Optional.of(user(2L, "trainer")));
        when(trainerRepository.findByUserId(2L)).thenReturn(Optional.of(trainer(20L, 2L)));

        when(trainingTypeRepository.findByName(TrainingTypeName.ZUMBA)).thenReturn(Optional.empty());

        assertThrows(TrainingTypeNotFoundException.class, () ->
                service.create("trainee", "trainer", "name", LocalDate.now(), TrainingTypeName.ZUMBA, 45));

        verify(trainingRepository, never()).save(any());
    }


    @Test
    void select_returnsTraining_whenExists() {
        Training training = new Training();
        training.setId(100L);
        when(trainingRepository.findById(100L)).thenReturn(Optional.of(training));

        Training result = service.select(100L);
        assertSame(training, result);
    }

    @Test
    void select_throwsTrainingNotFound_whenMissing() {
        when(trainingRepository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> service.select(404L));
    }
    
}
