package com.example.gymyou.unit.service.training;

import com.example.gymyou.client.messaging.WorkloadEventMessage;
import com.example.gymyou.client.messaging.WorkloadEventPublisher;
import com.example.gymyou.client.trainerworkloadservice.TrainerWorkloadServiceClientAdapter;
import com.example.gymyou.client.trainerworkloadservice.dto.ActionType;
import com.example.gymyou.client.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.exception.TrainingNotFoundException;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.TrainingRepository;
import com.example.gymyou.service.mappers.training.TrainingEntityToTrainingMapper;
import com.example.gymyou.service.training.TraineeFilter;
import com.example.gymyou.service.training.TrainerFilter;
import com.example.gymyou.service.training.TrainingServiceImpl;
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
    @Mock
    private TrainerWorkloadServiceClientAdapter trainerWorkloadServiceClientAdapter;
    @Mock
    private WorkloadEventPublisher workloadEventPublisher;

    private TrainingServiceImpl trainingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        trainingService = new TrainingServiceImpl(
                traineeRepository,
                trainerRepository,
                trainingRepository,
                trainingMapper,
                trainerWorkloadServiceClientAdapter,
                workloadEventPublisher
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
        trainerEntity.setFirstName("John");
        trainerEntity.setLastName("Doe");
        trainerEntity.setActive(true);
        return trainerEntity;
    }

    private TrainingEntity trainingEntity(TraineeEntity trainee, TrainerEntity trainer) {
        TrainingEntity trainingEntity = new TrainingEntity();
        trainingEntity.setId(100L);
        trainingEntity.setTrainee(trainee);
        trainingEntity.setTrainer(trainer);
        trainingEntity.setTrainingName("Test");
        trainingEntity.setTrainingType(TrainingTypeName.FITNESS);
        trainingEntity.setTrainingDuration(60);
        trainingEntity.setTrainingDate(LocalDate.of(2024, 1, 10));
        return trainingEntity;
    }

    @Test
    void givenValidData_whenCreate_thenSavesTrainingPublishesAddEventAndReturnsMappedModel() {
        String traineeUsername = "trainee.u";
        String trainerUsername = "trainer.u";
        LocalDate date = LocalDate.of(2024, 1, 5);

        TraineeEntity traineeEntity = trainee(traineeUsername);
        TrainerEntity trainerEntity = trainer(trainerUsername);

        when(traineeRepository.findByUsername(traineeUsername))
                .thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findByUsername(trainerUsername))
                .thenReturn(Optional.of(trainerEntity));

        TrainingEntity savedTrainingEntity = trainingEntity(traineeEntity, trainerEntity);
        when(trainingRepository.save(any(TrainingEntity.class))).thenReturn(savedTrainingEntity);

        Training mappedTrainingEntity = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(savedTrainingEntity)).thenReturn(mappedTrainingEntity);

        Training result = trainingService.create(
                traineeUsername,
                trainerUsername,
                "Cardio",
                date,
                TrainingTypeName.FITNESS,
                45
        );

        assertSame(mappedTrainingEntity, result);

        ArgumentCaptor<TrainingEntity> entityCaptor = ArgumentCaptor.forClass(TrainingEntity.class);
        verify(trainingRepository).save(entityCaptor.capture());
        TrainingEntity toSave = entityCaptor.getValue();

        assertSame(traineeEntity, toSave.getTrainee());
        assertSame(trainerEntity, toSave.getTrainer());
        assertEquals("Cardio", toSave.getTrainingName());
        assertEquals(date, toSave.getTrainingDate());
        assertEquals(TrainingTypeName.FITNESS, toSave.getTrainingType());
        assertEquals(45, toSave.getTrainingDuration());

        ArgumentCaptor<WorkloadEventMessage> messageCaptor =
                ArgumentCaptor.forClass(WorkloadEventMessage.class);
        ArgumentCaptor<String> eventIdCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> occurredAtCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> txIdCaptor = ArgumentCaptor.forClass(String.class);

        verify(workloadEventPublisher).publish(
                messageCaptor.capture(),
                eventIdCaptor.capture(),
                occurredAtCaptor.capture(),
                txIdCaptor.capture()
        );

        WorkloadEventMessage msg = messageCaptor.getValue();
        String eventId = eventIdCaptor.getValue();
        String occurredAt = occurredAtCaptor.getValue();
        String txId = txIdCaptor.getValue();

        assertNotNull(msg);
        assertEquals(trainerUsername, msg.getTrainerUsername());
        assertEquals("John", msg.getTrainerFirstName());
        assertEquals("Doe", msg.getTrainerLastName());
        assertTrue(msg.isActive());
        assertEquals(date, msg.getTrainingDate());
        assertEquals(45, msg.getTrainingDurationMinutes());
        assertEquals(ActionType.ADD, msg.getActionType());

        assertNotNull(eventId);
        assertFalse(eventId.isBlank());

        assertNotNull(occurredAt);
        assertFalse(occurredAt.isBlank());

        assertNotNull(txId);
        assertFalse(txId.isBlank());

        InOrder inOrder = inOrder(
                traineeRepository,
                trainerRepository,
                trainingRepository,
                workloadEventPublisher,
                trainingMapper
        );
        inOrder.verify(traineeRepository).findByUsername(traineeUsername);
        inOrder.verify(trainerRepository).findByUsername(trainerUsername);
        inOrder.verify(trainingRepository).save(any(TrainingEntity.class));
        inOrder.verify(workloadEventPublisher).publish(
                any(WorkloadEventMessage.class),
                anyString(),
                anyString(),
                anyString()
        );
        inOrder.verify(trainingMapper).mapTrainingEntityToTraining(savedTrainingEntity);

        verifyNoMoreInteractions(
                traineeRepository,
                trainerRepository,
                trainingRepository,
                trainingMapper,
                workloadEventPublisher
        );
    }

    @Test
    void givenMissingTrainee_whenCreate_thenThrowsAndDoesNotSaveOrPublishEvent() {
        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class, () -> trainingService.create(
                "missing",
                "trainer.u",
                "Test",
                LocalDate.now(),
                TrainingTypeName.FITNESS,
                30
        ));

        verify(traineeRepository).findByUsername("missing");
        verifyNoInteractions(trainerRepository, trainingRepository, trainingMapper, workloadEventPublisher);
        verifyNoMoreInteractions(traineeRepository);
    }

    @Test
    void givenMissingTrainer_whenCreate_thenThrowsAndDoesNotSaveOrPublishEvent() {
        when(traineeRepository.findByUsername("t1")).thenReturn(Optional.of(trainee("t1")));
        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class, () -> trainingService.create(
                "t1",
                "missing",
                "Test",
                LocalDate.now(),
                TrainingTypeName.FITNESS,
                30
        ));

        verify(traineeRepository).findByUsername("t1");
        verify(trainerRepository).findByUsername("missing");
        verifyNoInteractions(trainingRepository, trainingMapper, workloadEventPublisher);
        verifyNoMoreInteractions(traineeRepository, trainerRepository);
    }

    @Test
    void givenExistingTraining_whenDelete_thenPublishesDeleteEventAndDeletesEntity() {
        Long id = 100L;

        TraineeEntity trainee = trainee("trainee.u");
        TrainerEntity trainer = trainer("trainer.u");
        TrainingEntity entity = trainingEntity(trainee, trainer);
        entity.setTrainingDate(LocalDate.of(2024, 3, 1));
        entity.setTrainingDuration(90);

        when(trainingRepository.findById(id)).thenReturn(Optional.of(entity));

        trainingService.delete(id);

        InOrder inOrder = inOrder(trainingRepository, workloadEventPublisher);
        inOrder.verify(trainingRepository).findById(id);

        ArgumentCaptor<WorkloadEventMessage> messageCaptor =
                ArgumentCaptor.forClass(WorkloadEventMessage.class);
        ArgumentCaptor<String> eventIdCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> occurredAtCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> txIdCaptor = ArgumentCaptor.forClass(String.class);

        inOrder.verify(workloadEventPublisher).publish(
                messageCaptor.capture(),
                eventIdCaptor.capture(),
                occurredAtCaptor.capture(),
                txIdCaptor.capture()
        );

        inOrder.verify(trainingRepository).delete(entity);

        WorkloadEventMessage msg = messageCaptor.getValue();
        String eventId = eventIdCaptor.getValue();
        String occurredAt = occurredAtCaptor.getValue();
        String txId = txIdCaptor.getValue();

        assertNotNull(msg);
        assertEquals("trainer.u", msg.getTrainerUsername());
        assertEquals("John", msg.getTrainerFirstName());
        assertEquals("Doe", msg.getTrainerLastName());
        assertTrue(msg.isActive());
        assertEquals(LocalDate.of(2024, 3, 1), msg.getTrainingDate());
        assertEquals(90, msg.getTrainingDurationMinutes());
        assertEquals(ActionType.DELETE, msg.getActionType());

        assertNotNull(eventId);
        assertFalse(eventId.isBlank());

        assertNotNull(occurredAt);
        assertFalse(occurredAt.isBlank());

        assertNotNull(txId);
        assertFalse(txId.isBlank());

        verifyNoMoreInteractions(trainingRepository, workloadEventPublisher);
        verifyNoInteractions(traineeRepository, trainerRepository, trainingMapper);
    }

    @Test
    void givenMissingTraining_whenDelete_thenThrowsAndDoesNotPublishEventOrDelete() {
        when(trainingRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TrainingNotFoundException.class, () -> trainingService.delete(999L));

        verify(trainingRepository).findById(999L);
        verify(trainingRepository, never()).delete(any(TrainingEntity.class));
        verifyNoInteractions(workloadEventPublisher, traineeRepository, trainerRepository, trainingMapper);
        verifyNoMoreInteractions(trainingRepository);
    }

    @Test
    void givenFilter_whenFindTraineeTrainings_thenUsesPatternAndMapsEntities() {
        String traineeUsername = "trainee.u";
        TraineeFilter filter = new TraineeFilter(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 31),
                "Alex",
                TrainingTypeName.FITNESS
        );

        TrainingEntity entity = trainingEntity(trainee(traineeUsername), trainer("trainer.u"));

        when(trainingRepository.findTraineeTrainings(
                eq(traineeUsername),
                eq(LocalDate.of(2024, 1, 1)),
                eq(LocalDate.of(2024, 1, 31)),
                eq("%Alex%"),
                eq(TrainingTypeName.FITNESS)
        )).thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(entity)).thenReturn(mapped);

        List<Training> result = trainingService.findTraineeTrainings(traineeUsername, filter);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(trainingRepository).findTraineeTrainings(
                traineeUsername,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 31),
                "%Alex%",
                TrainingTypeName.FITNESS
        );
        verify(trainingMapper).mapTrainingEntityToTraining(entity);

        verifyNoMoreInteractions(trainingRepository, trainingMapper);
        verifyNoInteractions(traineeRepository, trainerRepository, workloadEventPublisher);
    }

    @Test
    void givenNullFilter_whenFindTraineeTrainings_thenPassesNullsToRepository() {
        String traineeUsername = "trainee.u";

        TrainingEntity entity = trainingEntity(trainee(traineeUsername), trainer("trainer.u"));

        when(trainingRepository.findTraineeTrainings(traineeUsername, null, null, null, null))
                .thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(entity)).thenReturn(mapped);

        List<Training> result = trainingService.findTraineeTrainings(traineeUsername, null);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(trainingRepository).findTraineeTrainings(traineeUsername, null, null, null, null);
        verify(trainingMapper).mapTrainingEntityToTraining(entity);

        verifyNoMoreInteractions(trainingRepository, trainingMapper);
        verifyNoInteractions(traineeRepository, trainerRepository, workloadEventPublisher);
    }

    @Test
    void givenFilter_whenFindTrainerTrainings_thenUsesPatternAndMapsEntities() {
        String trainerUsername = "trainer.u";
        TrainerFilter filter = new TrainerFilter(
                LocalDate.of(2024, 2, 1),
                LocalDate.of(2024, 2, 28),
                "Pete"
        );

        TrainingEntity entity = trainingEntity(trainee("trainee.u"), trainer(trainerUsername));

        when(trainingRepository.findTrainerTrainings(
                eq(trainerUsername),
                eq(LocalDate.of(2024, 2, 1)),
                eq(LocalDate.of(2024, 2, 28)),
                eq("%Pete%")
        )).thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(entity)).thenReturn(mapped);

        List<Training> result = trainingService.findTrainerTrainings(trainerUsername, filter);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(trainingRepository).findTrainerTrainings(
                trainerUsername,
                LocalDate.of(2024, 2, 1),
                LocalDate.of(2024, 2, 28),
                "%Pete%"
        );
        verify(trainingMapper).mapTrainingEntityToTraining(entity);

        verifyNoMoreInteractions(trainingRepository, trainingMapper);
        verifyNoInteractions(traineeRepository, trainerRepository, workloadEventPublisher);
    }

    @Test
    void givenNullFilter_whenFindTrainerTrainings_thenPassesNullsToRepository() {
        String trainerUsername = "trainer.u";

        TrainingEntity entity = trainingEntity(trainee("trainee.u"), trainer(trainerUsername));

        when(trainingRepository.findTrainerTrainings(trainerUsername, null, null, null))
                .thenReturn(List.of(entity));

        Training mapped = new Training();
        when(trainingMapper.mapTrainingEntityToTraining(entity)).thenReturn(mapped);

        List<Training> result = trainingService.findTrainerTrainings(trainerUsername, null);

        assertEquals(1, result.size());
        assertSame(mapped, result.getFirst());

        verify(trainingRepository).findTrainerTrainings(trainerUsername, null, null, null);
        verify(trainingMapper).mapTrainingEntityToTraining(entity);

        verifyNoMoreInteractions(trainingRepository, trainingMapper);
        verifyNoInteractions(traineeRepository, trainerRepository, workloadEventPublisher);
    }

    @Test
    void whenGetTrainingTypes_thenReturnsAllEnumValues() {
        List<TrainingTypeName> result = trainingService.getTrainingTypes();
        assertEquals(List.of(TrainingTypeName.values()), result);
    }

    @Test
    void givenUsername_whenGetTrainerMonthlySummary_thenDelegatesToWorkloadServiceAndReturnsResponse() {
        String username = "trainer.u";

        MonthlyWorkloadResponse expected = mock(MonthlyWorkloadResponse.class);
        when(trainerWorkloadServiceClientAdapter.getSummary(username)).thenReturn(expected);

        MonthlyWorkloadResponse result = trainingService.getTrainerMonthlySummary(username);

        assertSame(expected, result);

        verify(trainerWorkloadServiceClientAdapter).getSummary(username);
        verifyNoMoreInteractions(trainerWorkloadServiceClientAdapter);

        verifyNoInteractions(traineeRepository, trainerRepository, trainingRepository, trainingMapper);
    }

    @Test
    void givenAdapterThrows_whenGetTrainerMonthlySummary_thenPropagatesException() {
        String username = "trainer.u";

        RuntimeException ex = new RuntimeException("boom");
        when(trainerWorkloadServiceClientAdapter.getSummary(username)).thenThrow(ex);

        RuntimeException thrown =
                assertThrows(RuntimeException.class, () -> trainingService.getTrainerMonthlySummary(username));

        assertSame(ex, thrown);

        verify(trainerWorkloadServiceClientAdapter).getSummary(username);
        verifyNoMoreInteractions(trainerWorkloadServiceClientAdapter);

        verifyNoInteractions(traineeRepository, trainerRepository, trainingRepository, trainingMapper);
    }
}
