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
import com.example.gymyou.service.mappers.training.TrainingEntityToTrainingMapper;
import com.example.gymyou.service.users.UserAuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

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
    private TrainingServiceImpl service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new TrainingServiceImpl(
                userAuthenticationService,
                traineeRepository,
                trainerRepository,
                trainingRepository,
                trainingEntityToTrainingMapper
        );
    }

    private TraineeEntity traineeEntity(String username) {
        TraineeEntity traineeEntity = new TraineeEntity();
        traineeEntity.setId(10L);
        traineeEntity.setUsername(username);
        return traineeEntity;
    }

    private TrainerEntity trainerEntity(String username) {
        TrainerEntity trainerEntity = new TrainerEntity();
        trainerEntity.setId(20L);
        trainerEntity.setUsername(username);
        return trainerEntity;
    }

    private TrainingEntity trainingEntity() {
        TrainingEntity trainingEntity = new TrainingEntity();
        trainingEntity.setId(1L);
        trainingEntity.setTrainingName("Some training");
        trainingEntity.setTrainingType(TrainingTypeName.FITNESS);
        trainingEntity.setTrainingDate(LocalDate.of(2024, 1, 10));
        trainingEntity.setTrainingDuration(60);
        return trainingEntity;
    }

    @Test
    void givenValidData_whenCreate_thenAuthenticatesPersistsAndReturnsMappedTraining() {
        String callerUsername = "admin.u";
        String callerPassword = "pwd";
        String traineeUsername = "trainee.u";
        String trainerUsername = "trainer.u";
        String trainingName = "Cardio";
        LocalDate trainingDate = LocalDate.of(2024, 1, 5);
        TrainingTypeName type = TrainingTypeName.FITNESS;
        Integer duration = 45;

        TraineeEntity traineeEntity = traineeEntity(traineeUsername);
        TrainerEntity trainerEntity = trainerEntity(trainerUsername);

        when(traineeRepository.findByUsername(traineeUsername))
                .thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.of(trainerEntity));

        TrainingEntity savedEntity = trainingEntity();
        when(trainingRepository.save(any(TrainingEntity.class)))
                .thenReturn(savedEntity);

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(savedEntity))
                .thenReturn(mapped);

        Training result = service.create(
                callerUsername,
                callerPassword,
                traineeUsername,
                trainerUsername,
                trainingName,
                trainingDate,
                type,
                duration
        );

        assertSame(mapped, result);

        verify(userAuthenticationService)
                .authenticateUser(callerUsername, callerPassword);
        verify(traineeRepository).findByUsername(traineeUsername);
        verify(trainerRepository).findByUsername(trainerUsername);
        verify(trainingRepository).save(any(TrainingEntity.class));
        verify(trainingEntityToTrainingMapper).mapTrainingEntityToTraining(savedEntity);

        ArgumentCaptor<TrainingEntity> captor = ArgumentCaptor.forClass(TrainingEntity.class);
        verify(trainingRepository).save(captor.capture());
        TrainingEntity toSave = captor.getValue();
        assertSame(traineeEntity, toSave.getTrainee());
        assertSame(trainerEntity, toSave.getTrainer());
        assertEquals(trainingName, toSave.getTrainingName());
        assertEquals(trainingDate, toSave.getTrainingDate());
        assertEquals(type, toSave.getTrainingType());
        assertEquals(duration, toSave.getTrainingDuration());
    }

    @Test
    void givenMissingTrainee_whenCreate_thenThrowsTraineeNotFoundException() {
        String traineeUsername = "missing.trainee";

        when(traineeRepository.findByUsername(traineeUsername))
                .thenReturn(Optional.empty());

        TraineeNotFoundException ex = assertThrows(
                TraineeNotFoundException.class,
                () -> service.create(
                        "admin.u",
                        "pwd",
                        traineeUsername,
                        "trainer.u",
                        "Cardio",
                        LocalDate.now(),
                        TrainingTypeName.FITNESS,
                        60
                )
        );

        assertEquals(
                "Trainee not found for creating training: " + traineeUsername,
                ex.getMessage()
        );

        verify(userAuthenticationService)
                .authenticateUser("admin.u", "pwd");
        verify(traineeRepository).findByUsername(traineeUsername);
        verify(trainerRepository, never()).findByUsername(anyString());
        verify(trainingRepository, never()).save(any());
    }

    @Test
    void givenMissingTrainer_whenCreate_thenThrowsTrainerNotFoundException() {
        String traineeUsername = "trainee.u";
        String trainerUsername = "missing.trainer";

        when(traineeRepository.findByUsername(traineeUsername))
                .thenReturn(Optional.of(traineeEntity(traineeUsername)));
        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.empty());

        TrainerNotFoundException ex = assertThrows(
                TrainerNotFoundException.class,
                () -> service.create(
                        "admin.u",
                        "pwd",
                        traineeUsername,
                        trainerUsername,
                        "Cardio",
                        LocalDate.now(),
                        TrainingTypeName.FITNESS,
                        60
                )
        );

        assertEquals(
                "Trainer not found for creating training: " + trainerUsername,
                ex.getMessage()
        );

        verify(userAuthenticationService)
                .authenticateUser("admin.u", "pwd");
        verify(traineeRepository).findByUsername(traineeUsername);
        verify(trainerRepository).findByUsername(trainerUsername);
        verify(trainingRepository, never()).save(any());
    }

    @Test
    void givenFilter_whenFindTraineeTrainings_thenPassesLikePatternToRepositoryAndMaps() {
        String traineeUsername = "trainee.u";
        String password = "pwd";
        LocalDate fromDate = LocalDate.of(2024, 1, 1);
        LocalDate toDate = LocalDate.of(2024, 1, 31);
        String trainerName = "Alex";
        TrainingTypeName type = TrainingTypeName.FITNESS;

        TraineeFilter filter = new TraineeFilter(fromDate, toDate, trainerName, type);

        TrainingEntity entity = trainingEntity();
        when(trainingRepository.findTraineeTrainings(
                traineeUsername,
                fromDate,
                toDate,
                "%Alex%",
                type
        )).thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(entity))
                .thenReturn(mapped);

        List<Training> result = service.findTraineeTrainings(traineeUsername, password, filter);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(userAuthenticationService)
                .authenticateUser(traineeUsername, password);
        verify(trainingRepository).findTraineeTrainings(
                traineeUsername,
                fromDate,
                toDate,
                "%Alex%",
                type
        );
        verify(trainingEntityToTrainingMapper).mapTrainingEntityToTraining(entity);
    }

    @Test
    void givenNullFilter_whenFindTraineeTrainings_thenUsesEmptyFilterAndPassesNulls() {
        String traineeUsername = "trainee.u";
        String password = "pwd";

        TrainingEntity entity = trainingEntity();
        when(trainingRepository.findTraineeTrainings(
                traineeUsername,
                null,
                null,
                null,
                null
        )).thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(entity))
                .thenReturn(mapped);

        List<Training> result = service.findTraineeTrainings(traineeUsername, password, null);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(userAuthenticationService)
                .authenticateUser(traineeUsername, password);
        verify(trainingRepository).findTraineeTrainings(
                traineeUsername,
                null,
                null,
                null,
                null
        );
        verify(trainingEntityToTrainingMapper).mapTrainingEntityToTraining(entity);
    }

    @Test
    void givenBlankTrainerNameInFilter_whenFindTraineeTrainings_thenTrainerNamePassedAsNull() {
        String traineeUsername = "trainee.u";
        String password = "pwd";
        LocalDate fromDate = LocalDate.of(2024, 1, 1);
        LocalDate toDate = LocalDate.of(2024, 1, 31);

        TraineeFilter filter = new TraineeFilter(fromDate, toDate, "   ", TrainingTypeName.FITNESS);

        TrainingEntity entity = trainingEntity();
        when(trainingRepository.findTraineeTrainings(
                traineeUsername,
                fromDate,
                toDate,
                null,
                TrainingTypeName.FITNESS
        )).thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(entity))
                .thenReturn(mapped);

        List<Training> result = service.findTraineeTrainings(traineeUsername, password, filter);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(userAuthenticationService)
                .authenticateUser(traineeUsername, password);
        verify(trainingRepository).findTraineeTrainings(
                traineeUsername,
                fromDate,
                toDate,
                null,
                TrainingTypeName.FITNESS
        );
    }

    @Test
    void givenFilter_whenFindTrainerTrainings_thenPassesLikePatternToRepositoryAndMaps() {
        String trainerUsername = "trainer.u";
        String password = "pwd";
        LocalDate fromDate = LocalDate.of(2024, 2, 1);
        LocalDate toDate = LocalDate.of(2024, 2, 28);
        String traineeName = "Peter";

        TrainerFilter filter = new TrainerFilter(fromDate, toDate, traineeName);

        TrainingEntity entity = trainingEntity();
        when(trainingRepository.findTrainerTrainings(
                trainerUsername,
                fromDate,
                toDate,
                "%Peter%"
        )).thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(entity))
                .thenReturn(mapped);

        List<Training> result = service.findTrainerTrainings(trainerUsername, password, filter);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(userAuthenticationService)
                .authenticateUser(trainerUsername, password);
        verify(trainingRepository).findTrainerTrainings(
                trainerUsername,
                fromDate,
                toDate,
                "%Peter%"
        );
        verify(trainingEntityToTrainingMapper).mapTrainingEntityToTraining(entity);
    }

    @Test
    void givenNullFilter_whenFindTrainerTrainings_thenUsesEmptyFilterAndPassesNulls() {
        String trainerUsername = "trainer.u";
        String password = "pwd";

        TrainingEntity entity = trainingEntity();
        when(trainingRepository.findTrainerTrainings(
                trainerUsername,
                null,
                null,
                null
        )).thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(entity))
                .thenReturn(mapped);

        List<Training> result = service.findTrainerTrainings(trainerUsername, password, null);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(userAuthenticationService)
                .authenticateUser(trainerUsername, password);
        verify(trainingRepository).findTrainerTrainings(
                trainerUsername,
                null,
                null,
                null
        );
        verify(trainingEntityToTrainingMapper).mapTrainingEntityToTraining(entity);
    }

    @Test
    void givenBlankTraineeNameInFilter_whenFindTrainerTrainings_thenTraineeNamePassedAsNull() {
        String trainerUsername = "trainer.u";
        String password = "pwd";
        LocalDate fromDate = LocalDate.of(2024, 2, 1);
        LocalDate toDate = LocalDate.of(2024, 2, 28);

        TrainerFilter filter = new TrainerFilter(fromDate, toDate, "   ");

        TrainingEntity entity = trainingEntity();
        when(trainingRepository.findTrainerTrainings(
                trainerUsername,
                fromDate,
                toDate,
                null
        )).thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingEntityToTrainingMapper.mapTrainingEntityToTraining(entity))
                .thenReturn(mapped);

        List<Training> result = service.findTrainerTrainings(trainerUsername, password, filter);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(userAuthenticationService)
                .authenticateUser(trainerUsername, password);
        verify(trainingRepository).findTrainerTrainings(
                trainerUsername,
                fromDate,
                toDate,
                null
        );
    }

    @Test
    void givenUserAndPassword_whenGetTrainingTypes_thenAuthenticatesAndReturnsAllEnumValues() {
        String username = "user.u";
        String password = "pwd";

        List<TrainingTypeName> result = service.getTrainingTypes(username, password);

        verify(userAuthenticationService)
                .authenticateUser(username, password);

        TrainingTypeName[] allValues = TrainingTypeName.values();
        assertEquals(allValues.length, result.size());
        for (TrainingTypeName v : allValues) {
            assertTrue(result.contains(v));
        }
    }
}
