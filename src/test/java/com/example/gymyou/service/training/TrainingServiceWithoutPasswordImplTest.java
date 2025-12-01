//package com.example.gymyou.service.training;
//
//import com.example.gymyou.entity.TraineeEntity;
//import com.example.gymyou.entity.TrainerEntity;
//import com.example.gymyou.entity.TrainingEntity;
//import com.example.gymyou.exception.TraineeNotFoundException;
//import com.example.gymyou.exception.TrainerNotFoundException;
//import com.example.gymyou.model.Training;
//import com.example.gymyou.model.TrainingTypeName;
//import com.example.gymyou.repository.TraineeRepository;
//import com.example.gymyou.repository.TrainerRepository;
//import com.example.gymyou.repository.TrainingRepository;
//import com.example.gymyou.service.Mappers;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.*;
//
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.ArgumentMatchers.*;
//import static org.mockito.Mockito.*;
//
//class TrainingServiceWithoutPasswordImplTest {
//    @Mock
//    private TraineeRepository traineeRepository;
//    @Mock
//    private TrainerRepository trainerRepository;
//    @Mock
//    private TrainingRepository trainingRepository;
//    @Mock
//    private Mappers mappers;
//    private TrainingServiceWithoutPasswordImpl service;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        service = new TrainingServiceWithoutPasswordImpl(
//                traineeRepository,
//                trainerRepository,
//                trainingRepository,
//                mappers
//        );
//    }
//
//    private TraineeEntity traineeEntity(String username) {
//        TraineeEntity entity = new TraineeEntity();
//        entity.setId(1L);
//        entity.setUsername(username);
//        entity.setFirstName("Trainee");
//        entity.setLastName("User");
//        return entity;
//    }
//
//    private TrainerEntity trainerEntity(String username) {
//        TrainerEntity entity = new TrainerEntity();
//        entity.setId(2L);
//        entity.setUsername(username);
//        entity.setFirstName("Trainer");
//        entity.setLastName("User");
//        return entity;
//    }
//
//    private TrainingEntity trainingEntity(long id) {
//        TrainingEntity entity = new TrainingEntity();
//        entity.setId(id);
//        entity.setTrainingName("Cardio");
//        entity.setTrainingDate(LocalDate.of(2024, 1, 1));
//        entity.setTrainingType(TrainingTypeName.FITNESS);
//        entity.setTrainingDuration(60);
//        return entity;
//    }
//
//    @Test
//    void givenExistingTraineeAndTrainer_whenCreate_thenTrainingSavedAndMapped() {
//        String traineeUsername = "trainee.u";
//        String trainerUsername = "trainer.u";
//        String trainingName = "Morning Cardio";
//        LocalDate date = LocalDate.of(2024, 1, 2);
//        TrainingTypeName type = TrainingTypeName.FITNESS;
//        int duration = 45;
//
//        TraineeEntity traineeEntity = traineeEntity(traineeUsername);
//        TrainerEntity trainerEntity = trainerEntity(trainerUsername);
//
//        when(traineeRepository.findByUsername(traineeUsername))
//                .thenReturn(Optional.of(traineeEntity));
//        when(trainerRepository.findByUsername(trainerUsername))
//                .thenReturn(Optional.of(trainerEntity));
//
//        ArgumentCaptor<TrainingEntity> trainingCaptor = ArgumentCaptor.forClass(TrainingEntity.class);
//        when(trainingRepository.save(any(TrainingEntity.class))).thenAnswer(invocation -> {
//            TrainingEntity trainingEntity = invocation.getArgument(0);
//            trainingEntity.setId(10L);
//            return trainingEntity;
//        });
//
//        Training mappedTraining = new Training();
//        when(mappers.mapTrainingEntityToTraining(any(TrainingEntity.class)))
//                .thenReturn(mappedTraining);
//
//        Training result = service.create(
//                traineeUsername,
//                trainerUsername,
//                trainingName,
//                date,
//                type,
//                duration
//        );
//
//        verify(traineeRepository).findByUsername(traineeUsername);
//        verify(trainerRepository).findByUsername(trainerUsername);
//        verify(trainingRepository).save(trainingCaptor.capture());
//        verify(mappers).mapTrainingEntityToTraining(trainingCaptor.getValue());
//
//        TrainingEntity saved = trainingCaptor.getValue();
//        assertSame(traineeEntity, saved.getTrainee());
//        assertSame(trainerEntity, saved.getTrainer());
//        assertEquals(trainingName, saved.getTrainingName());
//        assertEquals(date, saved.getTrainingDate());
//        assertEquals(type, saved.getTrainingType());
//        assertEquals(duration, saved.getTrainingDuration());
//        assertSame(mappedTraining, result);
//    }
//
//    @Test
//    void givenMissingTrainee_whenCreate_thenThrowTraineeNotFoundAndDoNotSave() {
//        when(traineeRepository.findByUsername("missing"))
//                .thenReturn(Optional.empty());
//
//        assertThrows(TraineeNotFoundException.class, () ->
//                service.create("missing", "trainer.u",
//                        "Cardio", LocalDate.now(), TrainingTypeName.FITNESS, 30)
//        );
//
//        verify(trainerRepository, never()).findByUsername(anyString());
//        verify(trainingRepository, never()).save(any());
//        verify(mappers, never()).mapTrainingEntityToTraining(any());
//    }
//
//    @Test
//    void givenExistingTraineeButMissingTrainer_whenCreate_thenThrowTrainerNotFoundAndDoNotSave() {
//        String traineeUsername = "trainee.u";
//        when(traineeRepository.findByUsername(traineeUsername))
//                .thenReturn(Optional.of(traineeEntity(traineeUsername)));
//        when(trainerRepository.findByUsername("missing.trainer"))
//                .thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class, () ->
//                service.create(traineeUsername, "missing.trainer",
//                        "Cardio", LocalDate.now(), TrainingTypeName.FITNESS, 30)
//        );
//
//        verify(trainingRepository, never()).save(any());
//        verify(mappers, never()).mapTrainingEntityToTraining(any());
//    }
//
//    @Test
//    void givenNullFilter_whenFindTraineeTrainings_thenCallRepositoryWithNullsAndMapResults() {
//        String traineeUsername = "trainee.u";
//        TrainingEntity trainingEntity1 = trainingEntity(1L);
//        TrainingEntity trainingEntity2 = trainingEntity(2L);
//
//        when(trainingRepository.findTraineeTrainings(eq(traineeUsername),
//                isNull(), isNull(), isNull(), isNull()))
//                .thenReturn(List.of(trainingEntity1, trainingEntity2));
//
//        Training t1 = new Training();
//        Training t2 = new Training();
//        when(mappers.mapTrainingEntityToTraining(trainingEntity1)).thenReturn(t1);
//        when(mappers.mapTrainingEntityToTraining(trainingEntity2)).thenReturn(t2);
//
//        List<Training> result = service.findTraineeTrainings(traineeUsername, null);
//
//        assertEquals(2, result.size());
//        assertSame(t1, result.get(0));
//        assertSame(t2, result.get(1));
//
//        verify(trainingRepository).findTraineeTrainings(eq(traineeUsername),
//                isNull(), isNull(), isNull(), isNull());
//        verify(mappers).mapTrainingEntityToTraining(trainingEntity1);
//        verify(mappers).mapTrainingEntityToTraining(trainingEntity2);
//    }
//
//    @Test
//    void givenFilter_whenFindTraineeTrainings_thenPassFilterValuesToRepository() {
//        String traineeUsername = "trainee.u";
//        LocalDate fromDate = LocalDate.of(2024, 1, 1);
//        LocalDate toDate = LocalDate.of(2024, 1, 31);
//        String trainerName = "Alex";
//        TrainingTypeName type = TrainingTypeName.FITNESS;
//
//        TraineeFilter filter = new TraineeFilter(fromDate, toDate, trainerName, type);
//
//        TrainingEntity trainingEntity = trainingEntity(1L);
//        when(trainingRepository.findTraineeTrainings(traineeUsername, fromDate, toDate, trainerName, type))
//                .thenReturn(List.of(trainingEntity));
//
//        Training mapped = new Training();
//        when(mappers.mapTrainingEntityToTraining(trainingEntity)).thenReturn(mapped);
//
//        List<Training> result = service.findTraineeTrainings(traineeUsername, filter);
//
//        assertEquals(1, result.size());
//        assertSame(mapped, result.getFirst());
//
//        verify(trainingRepository).findTraineeTrainings(traineeUsername, fromDate, toDate, trainerName, type);
//        verify(mappers).mapTrainingEntityToTraining(trainingEntity);
//    }
//
//    @Test
//    void givenNullFilter_whenFindTrainerTrainings_thenCallRepositoryWithNullsAndMapResults() {
//        String trainerUsername = "trainer.u";
//        TrainingEntity trainingEntity1 = trainingEntity(1L);
//        TrainingEntity trainingEntity2 = trainingEntity(2L);
//
//        when(trainingRepository.findTrainerTrainings(eq(trainerUsername),
//                isNull(), isNull(), isNull()))
//                .thenReturn(List.of(trainingEntity1, trainingEntity2));
//
//        Training training1 = new Training();
//        Training training2 = new Training();
//        when(mappers.mapTrainingEntityToTraining(trainingEntity1)).thenReturn(training1);
//        when(mappers.mapTrainingEntityToTraining(trainingEntity2)).thenReturn(training2);
//
//        List<Training> result = service.findTrainerTrainings(trainerUsername, null);
//
//        assertEquals(2, result.size());
//        assertSame(training1, result.get(0));
//        assertSame(training2, result.get(1));
//
//        verify(trainingRepository).findTrainerTrainings(eq(trainerUsername),
//                isNull(), isNull(), isNull());
//        verify(mappers).mapTrainingEntityToTraining(trainingEntity1);
//        verify(mappers).mapTrainingEntityToTraining(trainingEntity2);
//    }
//
//    @Test
//    void givenFilter_whenFindTrainerTrainings_thenPassFilterValuesToRepository() {
//        String trainerUsername = "trainer.u";
//        LocalDate fromDate = LocalDate.of(2024, 2, 1);
//        LocalDate toDate = LocalDate.of(2024, 2, 28);
//        String traineeName = "John";
//
//        TrainerFilter filter = new TrainerFilter(fromDate, toDate, traineeName);
//
//        TrainingEntity trainingEntity = trainingEntity(3L);
//        when(trainingRepository.findTrainerTrainings(trainerUsername, fromDate, toDate, traineeName))
//                .thenReturn(List.of(trainingEntity));
//
//        Training mapped = new Training();
//        when(mappers.mapTrainingEntityToTraining(trainingEntity)).thenReturn(mapped);
//
//        List<Training> result = service.findTrainerTrainings(trainerUsername, filter);
//
//        assertEquals(1, result.size());
//        assertSame(mapped, result.getFirst());
//
//        verify(trainingRepository).findTrainerTrainings(trainerUsername, fromDate, toDate, traineeName);
//        verify(mappers).mapTrainingEntityToTraining(trainingEntity);
//    }
//}
