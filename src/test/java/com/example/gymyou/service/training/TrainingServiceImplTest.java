package com.example.gymyou.service.training;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.TrainingRepository;
import com.example.gymyou.service.users.UserAuthenticationService;
import com.example.gymyou.service.mappers.TrainingEntityToTrainingMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrainingServiceImplTest {

    @Mock
    private UserAuthenticationService userAuthenticationService;
    @Mock
    private TraineeRepository traineeRepository;
    @Mock
    private TrainerRepository trainerRepository;
    @Mock
    private TrainingRepository trainingRepository;
    @Mock
    private TrainingEntityToTrainingMapper trainingEntityToTrainingMapper;

    @InjectMocks
    private TrainingServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private TraineeEntity traineeEntity(String username) {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setId(10L);
        trainee.setUsername(username);
        trainee.setPassword("pwd");
        trainee.setActive(true);
        return trainee;
    }

    private TrainerEntity trainerEntity(String username) {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setId(20L);
        trainer.setUsername(username);
        trainer.setPassword("pwd");
        trainer.setActive(true);
        return trainer;
    }

    private TrainingEntity trainingEntity(long id) {
        TrainingEntity trainingEntity = new TrainingEntity();
        trainingEntity.setId(id);
        return trainingEntity;
    }

    @Test
    void givenExistingTraineeAndTrainer_whenCreate_thenSavesAndReturnsMappedTraining() {
        String creatorUsername = "creator.user";
        String creatorPassword = "creatorPwd";
        String traineeUsername = "trainee.u";
        String trainerUsername = "trainer.u";
        String trainingName = "Cardio";
        LocalDate date = LocalDate.of(2024, 1, 10);
        TrainingTypeName type = TrainingTypeName.FITNESS;
        Integer duration = 60;

        TraineeEntity trainee = traineeEntity(traineeUsername);
        TrainerEntity trainer = trainerEntity(trainerUsername);

        when(traineeRepository.findByUsername(traineeUsername)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsername(trainerUsername)).thenReturn(Optional.of(trainer));

        when(trainingRepository.save(any(TrainingEntity.class)))
                .thenAnswer(invocation -> {
                    TrainingEntity entity = invocation.getArgument(0);
                    entity.setId(100L);
                    return entity;
                });

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(any(TrainingEntity.class)))
                .thenReturn(mapped);

        Training result = service.create(
                creatorUsername,
                creatorPassword,
                traineeUsername,
                trainerUsername,
                trainingName,
                date,
                type,
                duration
        );

        assertSame(mapped, result);

        verify(userAuthenticationService).authenticateUser(creatorUsername, creatorPassword);
        verify(traineeRepository).findByUsername(traineeUsername);
        verify(trainerRepository).findByUsername(trainerUsername);

        ArgumentCaptor<TrainingEntity> captor = ArgumentCaptor.forClass(TrainingEntity.class);
        verify(trainingRepository).save(captor.capture());
        TrainingEntity saved = captor.getValue();

        assertSame(trainee, saved.getTrainee());
        assertSame(trainer, saved.getTrainer());
        assertEquals(trainingName, saved.getTrainingName());
        assertEquals(date, saved.getTrainingDate());
        assertEquals(type, saved.getTrainingType());
        assertEquals(duration, saved.getTrainingDuration());

        verify(trainingEntityToTrainingMapper).mapTrainingEntityToTraining(saved);
    }

    @Test
    void givenMissingTrainee_whenCreate_thenThrowsTraineeNotFoundException() {
        String creatorUsername = "creator.user";
        String creatorPassword = "creatorPwd";
        String traineeUsername = "missing.trainee";
        String trainerUsername = "trainer.u";

        when(traineeRepository.findByUsername(traineeUsername)).thenReturn(Optional.empty());

        TraineeNotFoundException ex = assertThrows(
                TraineeNotFoundException.class,
                () -> service.create(
                        creatorUsername,
                        creatorPassword,
                        traineeUsername,
                        trainerUsername,
                        "Cardio",
                        LocalDate.now(),
                        TrainingTypeName.FITNESS,
                        60
                )
        );

        assertEquals("Trainee not found for creating training: " + traineeUsername, ex.getMessage());

        verify(userAuthenticationService).authenticateUser(creatorUsername, creatorPassword);
        verify(traineeRepository).findByUsername(traineeUsername);
        verifyNoInteractions(trainerRepository);
        verifyNoInteractions(trainingRepository);
        verifyNoInteractions(trainingEntityToTrainingMapper);
    }

    @Test
    void givenMissingTrainer_whenCreate_thenThrowsTrainerNotFoundException() {
        String creatorUsername = "creator.user";
        String creatorPassword = "creatorPwd";
        String traineeUsername = "trainee.u";
        String trainerUsername = "missing.trainer";

        TraineeEntity trainee = traineeEntity(traineeUsername);
        when(traineeRepository.findByUsername(traineeUsername)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsername(trainerUsername)).thenReturn(Optional.empty());

        TrainerNotFoundException ex = assertThrows(
                TrainerNotFoundException.class,
                () -> service.create(
                        creatorUsername,
                        creatorPassword,
                        traineeUsername,
                        trainerUsername,
                        "Cardio",
                        LocalDate.now(),
                        TrainingTypeName.FITNESS,
                        60
                )
        );

        assertEquals("Trainer not found for creating training: " + trainerUsername, ex.getMessage());

        verify(userAuthenticationService).authenticateUser(creatorUsername, creatorPassword);
        verify(traineeRepository).findByUsername(traineeUsername);
        verify(trainerRepository).findByUsername(trainerUsername);
        verifyNoInteractions(trainingRepository);
        verifyNoInteractions(trainingEntityToTrainingMapper);
    }

    @Test
    void givenFilter_whenFindTraineeTrainings_thenPassFilterValuesToRepositoryAndMapResult() {
        String traineeUsername = "trainee.u";
        String password = "pwd";
        LocalDate fromDate = LocalDate.of(2024, 1, 1);
        LocalDate toDate = LocalDate.of(2024, 1, 31);
        String trainerName = "Alex";
        TrainingTypeName type = TrainingTypeName.FITNESS;

        TraineeFilter filter = new TraineeFilter(fromDate, toDate, trainerName, type);

        TrainingEntity entity = trainingEntity(1L);
        when(trainingRepository.findTraineeTrainings(traineeUsername, fromDate, toDate, trainerName, type))
                .thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(entity)).thenReturn(mapped);

        List<Training> result = service.findTraineeTrainings(traineeUsername, password, filter);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(userAuthenticationService).authenticateUser(traineeUsername, password);
        verify(trainingRepository).findTraineeTrainings(traineeUsername, fromDate, toDate, trainerName, type);
        verify(trainingEntityToTrainingMapper).mapTrainingEntityToTraining(entity);
    }

    @Test
    void givenNullFilter_whenFindTraineeTrainings_thenUsesEmptyFilter() {
        String traineeUsername = "trainee.u";
        String password = "pwd";

        TrainingEntity entity = trainingEntity(1L);
        when(trainingRepository.findTraineeTrainings(traineeUsername, null, null, null, null))
                .thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(entity)).thenReturn(mapped);

        List<Training> result = service.findTraineeTrainings(traineeUsername, password, null);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(userAuthenticationService).authenticateUser(traineeUsername, password);
        verify(trainingRepository).findTraineeTrainings(traineeUsername, null, null, null, null);
        verify(trainingEntityToTrainingMapper).mapTrainingEntityToTraining(entity);
    }

    @Test
    void givenFilter_whenFindTrainerTrainings_thenPassFilterValuesToRepositoryAndMapResult() {
        String trainerUsername = "trainer.u";
        String password = "pwd";
        LocalDate fromDate = LocalDate.of(2024, 2, 1);
        LocalDate toDate = LocalDate.of(2024, 2, 28);
        String traineeName = "Peter";

        TrainerFilter filter = new TrainerFilter(fromDate, toDate, traineeName);

        TrainingEntity entity = trainingEntity(2L);
        when(trainingRepository.findTrainerTrainings(trainerUsername, fromDate, toDate, traineeName))
                .thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(entity)).thenReturn(mapped);

        List<Training> result = service.findTrainerTrainings(trainerUsername, password, filter);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(userAuthenticationService).authenticateUser(trainerUsername, password);
        verify(trainingRepository).findTrainerTrainings(trainerUsername, fromDate, toDate, traineeName);
        verify(trainingEntityToTrainingMapper).mapTrainingEntityToTraining(entity);
    }

    @Test
    void givenNullFilter_whenFindTrainerTrainings_thenUsesEmptyFilter() {
        String trainerUsername = "trainer.u";
        String password = "pwd";

        TrainingEntity entity = trainingEntity(2L);
        when(trainingRepository.findTrainerTrainings(trainerUsername, null, null, null))
                .thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(entity)).thenReturn(mapped);

        List<Training> result = service.findTrainerTrainings(trainerUsername, password, null);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(userAuthenticationService).authenticateUser(trainerUsername, password);
        verify(trainingRepository).findTrainerTrainings(trainerUsername, null, null, null);
        verify(trainingEntityToTrainingMapper).mapTrainingEntityToTraining(entity);
    }
}
