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
        TraineeEntity traineeEntity = new TraineeEntity();
        traineeEntity.setId(1L);
        traineeEntity.setUsername(username);
        return traineeEntity;
    }

    private TrainerEntity trainer(String username) {
        TrainerEntity trainerEntity = new TrainerEntity();
        trainerEntity.setId(2L);
        trainerEntity.setUsername(username);
        return trainerEntity;
    }

    private TrainingEntity trainingEntity() {
        TrainingEntity trainingEntity = new TrainingEntity();
        trainingEntity.setId(100L);
        trainingEntity.setTrainingName("Test");
        trainingEntity.setTrainingType(TrainingTypeName.FITNESS);
        trainingEntity.setTrainingDuration(60);
        trainingEntity.setTrainingDate(LocalDate.of(2024, 1, 10));
        return trainingEntity;
    }

    @Test
    void givenValidData_whenCreate_thenSavesTrainingAndReturnsMappedModel() {
        String traineeUsername = "trainee.u";
        String trainerUsername = "trainer.u";

        TraineeEntity traineeEntity = trainee(traineeUsername);
        TrainerEntity trainerEntity = trainer(trainerUsername);

        when(traineeRepository.findByUsername(traineeUsername))
                .thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.of(trainerEntity));

        TrainingEntity savedTrainingEntity = trainingEntity();
        when(trainingRepository.save(any())).thenReturn(savedTrainingEntity);

        Training mappedTrainingEntity = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(savedTrainingEntity)).thenReturn(mappedTrainingEntity);

        Training result = trainingService.create(
                traineeUsername,
                trainerUsername,
                "Cardio",
                LocalDate.of(2024,1,5),
                TrainingTypeName.FITNESS,
                45
        );

        assertSame(mappedTrainingEntity, result);
        verify(traineeRepository).findByUsername(traineeUsername);
        verify(trainerRepository).findByUsername(trainerUsername);
        verify(trainingRepository).save(any());
        verify(trainingMapper).mapTrainingEntityToTraining(savedTrainingEntity);

        ArgumentCaptor<TrainingEntity> captor = ArgumentCaptor.forClass(TrainingEntity.class);
        verify(trainingRepository).save(captor.capture());
        TrainingEntity toSave = captor.getValue();

        assertSame(traineeEntity, toSave.getTrainee());
        assertSame(trainerEntity, toSave.getTrainer());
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
        TraineeFilter traineeFilter = new TraineeFilter(
                LocalDate.of(2024,1,1),
                LocalDate.of(2024,1,31),
                "Alex",
                TrainingTypeName.FITNESS
        );

        TrainingEntity trainingEntity = trainingEntity();

        when(trainingRepository.findTraineeTrainings(
                eq(trainee),
                eq(LocalDate.of(2024,1,1)),
                eq(LocalDate.of(2024,1,31)),
                eq("%Alex%"),
                eq(TrainingTypeName.FITNESS)
        )).thenReturn(List.of(trainingEntity));

        Training training = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(trainingEntity)).thenReturn(training);

        List<Training> result = trainingService.findTraineeTrainings(trainee, traineeFilter);

        assertEquals(1, result.size());
        assertSame(training, result.getFirst());
    }

    @Test
    void givenNullFilter_whenFindTraineeTrainings_thenPassesNullsToRepository() {
        String trainee = "trainee.u";

        TrainingEntity trainingEntity = trainingEntity();
        when(trainingRepository.findTraineeTrainings(
                trainee, null, null, null, null
        )).thenReturn(List.of(trainingEntity));

        when(trainingMapper.mapTrainingEntityToTraining(trainingEntity))
                .thenReturn(new Training());

        List<Training> result = trainingService.findTraineeTrainings(trainee, null);

        assertEquals(1, result.size());
    }

    @Test
    void givenFilter_whenFindTrainerTrainings_thenReturnsMappedEntities() {
        String trainer = "trainer.u";
        TrainerFilter trainerFilter = new TrainerFilter(
                LocalDate.of(2024,2,1),
                LocalDate.of(2024,2,28),
                "Pete"
        );

        TrainingEntity trainingEntity = trainingEntity();

        when(trainingRepository.findTrainerTrainings(
                eq(trainer),
                eq(LocalDate.of(2024,2,1)),
                eq(LocalDate.of(2024,2,28)),
                eq("%Pete%")
        )).thenReturn(List.of(trainingEntity));

        Training training = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(trainingEntity)).thenReturn(training);

        List<Training> result = trainingService.findTrainerTrainings(trainer, trainerFilter);

        assertEquals(1, result.size());
        assertSame(training, result.getFirst());
    }

    @Test
    void givenEmptyFilter_whenFindTrainerTrainings_thenPassesNulls() {
        String trainer = "trainer.u";

        TrainingEntity trainingEntity = trainingEntity();
        when(trainingRepository.findTrainerTrainings(
                trainer, null, null, null
        )).thenReturn(List.of(trainingEntity));

        when(trainingMapper.mapTrainingEntityToTraining(trainingEntity))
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
