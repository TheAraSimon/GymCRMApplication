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
    private TraineeRepository traineeRepository;
    @Mock
    private TrainerRepository trainerRepository;
    @Mock
    private TrainingRepository trainingRepository;
    @Mock
    private TrainingEntityToTrainingMapper trainingMapper;

    private TrainingServiceImpl trainingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        trainingService = new TrainingServiceImpl(
                traineeRepository,
                trainerRepository,
                trainingRepository,
                trainingMapper
        );
    }

    private TraineeEntity trainee(String username) {
        TraineeEntity e = new TraineeEntity();
        e.setId(1L);
        e.setUsername(username);
        return e;
    }

    private TrainerEntity trainer(String username) {
        TrainerEntity e = new TrainerEntity();
        e.setId(2L);
        e.setUsername(username);
        return e;
    }

    private TrainingEntity trainingEntity() {
        TrainingEntity e = new TrainingEntity();
        e.setId(100L);
        e.setTrainingName("Test");
        e.setTrainingType(TrainingTypeName.FITNESS);
        e.setTrainingDuration(60);
        e.setTrainingDate(LocalDate.of(2024, 1, 10));
        return e;
    }

    @Test
    void givenValidData_whenCreate_thenSavesTrainingAndReturnsMappedModel() {
        String traineeUsername = "trainee.u";
        String trainerUsername = "trainer.u";

        TraineeEntity trainee = trainee(traineeUsername);
        TrainerEntity trainer = trainer(trainerUsername);

        when(traineeRepository.findByUsername(traineeUsername))
                .thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.of(trainer));

        TrainingEntity saved = trainingEntity();
        when(trainingRepository.save(any())).thenReturn(saved);

        Training mapped = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(saved)).thenReturn(mapped);

        Training result = trainingService.create(
                traineeUsername,
                trainerUsername,
                "Cardio",
                LocalDate.of(2024,1,5),
                TrainingTypeName.FITNESS,
                45
        );

        assertSame(mapped, result);
        verify(traineeRepository).findByUsername(traineeUsername);
        verify(trainerRepository).findByUsername(trainerUsername);
        verify(trainingRepository).save(any());
        verify(trainingMapper).mapTrainingEntityToTraining(saved);

        ArgumentCaptor<TrainingEntity> captor = ArgumentCaptor.forClass(TrainingEntity.class);
        verify(trainingRepository).save(captor.capture());
        TrainingEntity toSave = captor.getValue();

        assertSame(trainee, toSave.getTrainee());
        assertSame(trainer, toSave.getTrainer());
        assertEquals("Cardio", toSave.getTrainingName());
    }

    @Test
    void givenMissingTrainee_whenCreate_thenThrowsException() {
        when(traineeRepository.findByUsername("missing"))
                .thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class,
                () -> trainingService.create(
                        "missing",
                        "trainer",
                        "Test",
                        LocalDate.now(),
                        TrainingTypeName.FITNESS,
                        30
                ));

        verify(trainerRepository, never()).findByUsername(any());
        verify(trainingRepository, never()).save(any());
    }

    @Test
    void givenMissingTrainer_whenCreate_thenThrowsException() {
        when(traineeRepository.findByUsername("t1"))
                .thenReturn(Optional.of(trainee("t1")));

        when(trainerRepository.findByUsername("missing"))
                .thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> trainingService.create(
                        "t1",
                        "missing",
                        "Test",
                        LocalDate.now(),
                        TrainingTypeName.FITNESS,
                        30
                ));

        verify(trainingRepository, never()).save(any());
    }

    @Test
    void givenFilter_whenFindTraineeTrainings_thenReturnsMappedEntities() {
        String trainee = "trainee.u";
        TraineeFilter filter = new TraineeFilter(
                LocalDate.of(2024,1,1),
                LocalDate.of(2024,1,31),
                "Alex",
                TrainingTypeName.FITNESS
        );

        TrainingEntity entity = trainingEntity();

        when(trainingRepository.findTraineeTrainings(
                eq(trainee),
                eq(LocalDate.of(2024,1,1)),
                eq(LocalDate.of(2024,1,31)),
                eq("%Alex%"),
                eq(TrainingTypeName.FITNESS)
        )).thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(entity)).thenReturn(mapped);

        List<Training> result = trainingService.findTraineeTrainings(trainee, filter);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());
    }

    @Test
    void givenNullFilter_whenFindTraineeTrainings_thenPassesNullsToRepository() {
        String trainee = "trainee.u";

        TrainingEntity entity = trainingEntity();
        when(trainingRepository.findTraineeTrainings(
                trainee, null, null, null, null
        )).thenReturn(List.of(entity));

        when(trainingMapper.mapTrainingEntityToTraining(entity))
                .thenReturn(new Training());

        List<Training> result = trainingService.findTraineeTrainings(trainee, null);

        assertEquals(1, result.size());
    }

    @Test
    void givenFilter_whenFindTrainerTrainings_thenReturnsMappedEntities() {
        String trainer = "trainer.u";
        TrainerFilter filter = new TrainerFilter(
                LocalDate.of(2024,2,1),
                LocalDate.of(2024,2,28),
                "Pete"
        );

        TrainingEntity entity = trainingEntity();

        when(trainingRepository.findTrainerTrainings(
                eq(trainer),
                eq(LocalDate.of(2024,2,1)),
                eq(LocalDate.of(2024,2,28)),
                eq("%Pete%")
        )).thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(entity)).thenReturn(mapped);

        List<Training> result = trainingService.findTrainerTrainings(trainer, filter);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());
    }

    @Test
    void givenEmptyFilter_whenFindTrainerTrainings_thenPassesNulls() {
        String trainer = "trainer.u";

        TrainingEntity entity = trainingEntity();
        when(trainingRepository.findTrainerTrainings(
                trainer, null, null, null
        )).thenReturn(List.of(entity));

        when(trainingMapper.mapTrainingEntityToTraining(entity))
                .thenReturn(new Training());

        List<Training> result = trainingService.findTrainerTrainings(trainer, null);

        assertEquals(1, result.size());
    }

    @Test
    void whenGetTrainingTypes_thenReturnsAllEnumValues() {
        List<TrainingTypeName> result = trainingService.getTrainingTypes();
        assertEquals(List.of(TrainingTypeName.values()), result);
    }
}
