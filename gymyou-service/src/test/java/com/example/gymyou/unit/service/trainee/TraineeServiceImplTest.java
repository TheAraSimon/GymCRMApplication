package com.example.gymyou.unit.service.trainee;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.service.mappers.trainee.TraineeEntityToTraineeMapper;
import com.example.gymyou.service.mappers.trainer.TrainerEntityToTrainerMapper;
import com.example.gymyou.service.trainee.TraineeServiceImpl;
import com.example.gymyou.service.users.UserService;
import io.micrometer.core.instrument.Counter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TraineeServiceImplTest {

    @Mock
    private Counter traineeRegistrationCounter;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private UserService userService;

    @Mock
    private TraineeEntityToTraineeMapper traineeMapper;

    @Mock
    private TrainerEntityToTrainerMapper trainerMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private TraineeServiceImpl traineeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        traineeService = new TraineeServiceImpl(
                traineeRegistrationCounter,
                traineeRepository,
                trainerRepository,
                userService,
                traineeMapper,
                trainerMapper,
                passwordEncoder
        );
    }

    private TraineeEntity traineeEntity(String username, boolean active, LocalDate dateOfBirth, String address) {
        TraineeEntity traineeEntity = new TraineeEntity();
        traineeEntity.setId(10L);
        traineeEntity.setFirstName("John");
        traineeEntity.setLastName("Doe");
        traineeEntity.setUsername(username);
        traineeEntity.setPassword("encodedPwd");
        traineeEntity.setActive(active);
        traineeEntity.setDateOfBirth(dateOfBirth);
        traineeEntity.setAddress(address);
        traineeEntity.setTrainers(new LinkedHashSet<>());
        return traineeEntity;
    }

    private TrainerEntity trainerEntity(long id, String username) {
        TrainerEntity trainerEntity = new TrainerEntity();
        trainerEntity.setId(id);
        trainerEntity.setUsername(username);
        trainerEntity.setFirstName("F");
        trainerEntity.setLastName("L");
        return trainerEntity;
    }

    @Test
    void givenValidInput_whenCreate_thenEncodesPasswordIncrementsCounterSavesAndMaps() {
        String firstName = "John";
        String lastName = "Doe";
        LocalDate dateOfBirth = LocalDate.of(1990, 1, 1);
        String address = "Addr";

        when(userService.generateUsername(firstName, lastName)).thenReturn("John.Doe");
        when(userService.generatePassword()).thenReturn("pwd123");
        when(passwordEncoder.encode("pwd123")).thenReturn("encodedPwd");

        when(traineeRepository.save(any(TraineeEntity.class))).thenAnswer(inv -> {
            TraineeEntity traineeEntity = inv.getArgument(0);
            traineeEntity.setId(100L);
            return traineeEntity;
        });

        Trainee trainee = new Trainee();
        when(traineeMapper.mapTraineeEntityToTrainee(any(TraineeEntity.class))).thenReturn(trainee);

        Trainee result = traineeService.create(firstName, lastName, dateOfBirth, address);

        ArgumentCaptor<TraineeEntity> argumentCaptor = ArgumentCaptor.forClass(TraineeEntity.class);
        verify(traineeRepository).save(argumentCaptor.capture());
        TraineeEntity savedEntity = argumentCaptor.getValue();

        assertEquals("John", savedEntity.getFirstName());
        assertEquals("Doe", savedEntity.getLastName());
        assertEquals("John.Doe", savedEntity.getUsername());
        assertEquals("encodedPwd", savedEntity.getPassword());
        assertTrue(savedEntity.isActive());
        assertEquals(dateOfBirth, savedEntity.getDateOfBirth());
        assertEquals(address, savedEntity.getAddress());

        verify(userService).generateUsername(firstName, lastName);
        verify(userService).generatePassword();
        verify(passwordEncoder).encode("pwd123");
        verify(traineeRegistrationCounter).increment();
        verify(traineeMapper).mapTraineeEntityToTrainee(any(TraineeEntity.class));

        assertSame(trainee, result);
        assertEquals("pwd123", result.getPassword());
    }

    @Test
    void givenExistingTrainee_whenGetByUsername_thenReturnsMapped() {
        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.now(), "A");
        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));

        Trainee trainee = new Trainee();
        when(traineeMapper.mapTraineeEntityToTrainee(traineeEntity)).thenReturn(trainee);

        Trainee result = traineeService.getTraineeByUsername("John.Doe");

        assertSame(trainee, result);
        verify(traineeRepository).findByUsername("John.Doe");
        verify(traineeMapper).mapTraineeEntityToTrainee(traineeEntity);
        verifyNoInteractions(trainerRepository, trainerMapper, traineeRegistrationCounter, passwordEncoder);
    }

    @Test
    void givenMissingTrainee_whenGetByUsername_thenThrows() {
        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());
        assertThrows(TraineeNotFoundException.class,
                () -> traineeService.getTraineeByUsername("missing"));
    }

    @Test
    void givenExistingTrainee_whenGetTrainersList_thenMapsToModel() {
        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");

        TrainerEntity trainerEntity1 = trainerEntity(1L, "t1");
        TrainerEntity trainerEntity2 = trainerEntity(2L, "t2");

        traineeEntity.setTrainers(new LinkedHashSet<>(List.of(trainerEntity1, trainerEntity2)));

        when(traineeRepository.findWithTrainersByUsername("u")).thenReturn(Optional.of(traineeEntity));

        Trainer trainer1 = new Trainer();
        trainer1.setUsername("t1");

        Trainer trainer2 = new Trainer();
        trainer2.setUsername("t2");

        when(trainerMapper.mapTrainerEntityToTrainer(trainerEntity1)).thenReturn(trainer1);
        when(trainerMapper.mapTrainerEntityToTrainer(trainerEntity2)).thenReturn(trainer2);

        Set<Trainer> result = traineeService.getTraineesTrainersList("u");

        assertEquals(2, result.size());
        assertTrue(result.contains(trainer1));
        assertTrue(result.contains(trainer2));

        verify(traineeRepository).findWithTrainersByUsername("u");
        verify(trainerMapper).mapTrainerEntityToTrainer(trainerEntity1);
        verify(trainerMapper).mapTrainerEntityToTrainer(trainerEntity2);
    }


    @Test
    void givenMissingTrainee_whenGetTrainersList_thenThrows() {
        when(traineeRepository.findWithTrainersByUsername("missing")).thenReturn(Optional.empty());
        assertThrows(TraineeNotFoundException.class,
                () -> traineeService.getTraineesTrainersList("missing"));
    }

    @Test
    void givenExistingTrainee_whenUpdate_thenFieldsUpdatedAndSavedAndMapped() {
        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.of(1990, 1, 1), "Old");
        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));
        when(traineeRepository.save(traineeEntity)).thenReturn(traineeEntity);

        Trainee mapped = new Trainee();
        when(traineeMapper.mapTraineeEntityToTrainee(traineeEntity)).thenReturn(mapped);

        Trainee result = traineeService.update(
                "John.Doe",
                LocalDate.of(2000, 12, 12),
                "New",
                false
        );

        assertEquals(LocalDate.of(2000, 12, 12), traineeEntity.getDateOfBirth());
        assertEquals("New", traineeEntity.getAddress());
        assertFalse(traineeEntity.isActive());

        verify(traineeRepository).save(traineeEntity);
        assertSame(mapped, result);
    }

    @Test
    void givenMissingTrainee_whenUpdate_thenThrows() {
        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());
        assertThrows(TraineeNotFoundException.class, () ->
                traineeService.update("missing", LocalDate.now(), "A", true));
    }

    @Test
    void givenInactiveTrainee_whenActivate_thenBecomesActiveAndSaved() {
        TraineeEntity traineeEntity = traineeEntity("u", false, LocalDate.now(), "A");
        when(traineeRepository.findByUsername("u")).thenReturn(Optional.of(traineeEntity));

        traineeService.activate("u");

        assertTrue(traineeEntity.isActive());
        verify(traineeRepository).save(traineeEntity);
    }

    @Test
    void givenActiveTrainee_whenActivate_thenThrows() {
        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
        when(traineeRepository.findByUsername("u")).thenReturn(Optional.of(traineeEntity));

        assertThrows(IllegalStateException.class, () -> traineeService.activate("u"));
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void givenActiveTrainee_whenDeactivate_thenBecomesInactiveAndSaved() {
        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
        when(traineeRepository.findByUsername("u")).thenReturn(Optional.of(traineeEntity));

        traineeService.deactivate("u");

        assertFalse(traineeEntity.isActive());
        verify(traineeRepository).save(traineeEntity);
    }

    @Test
    void givenInactiveTrainee_whenDeactivate_thenThrows() {
        TraineeEntity traineeEntity = traineeEntity("u", false, LocalDate.now(), "A");
        when(traineeRepository.findByUsername("u")).thenReturn(Optional.of(traineeEntity));

        assertThrows(IllegalStateException.class, () -> traineeService.deactivate("u"));
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void givenExistingTrainee_whenDelete_thenRemoved() {
        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
        when(traineeRepository.findByUsername("u")).thenReturn(Optional.of(traineeEntity));

        traineeService.deleteByUsername("u");

        verify(traineeRepository).delete(traineeEntity);
    }

    @Test
    void givenMissingTrainee_whenDelete_thenThrows() {
        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());
        assertThrows(TraineeNotFoundException.class,
                () -> traineeService.deleteByUsername("missing"));
    }

    @Test
    void givenValidTrainers_whenUpdateTrainers_thenUpdatedAndSaved() {
        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
        when(traineeRepository.findWithTrainersByUsername("u")).thenReturn(Optional.of(traineeEntity));

        TrainerEntity t1 = trainerEntity(1L, "t1");
        TrainerEntity t2 = trainerEntity(2L, "t2");

        when(trainerRepository.findByUsername("t1")).thenReturn(Optional.of(t1));
        when(trainerRepository.findByUsername("t2")).thenReturn(Optional.of(t2));

        traineeService.updateTrainersOfTrainee("u", List.of("t1", "t2"));

        assertEquals(Set.of(t1, t2), traineeEntity.getTrainers());
        verify(traineeRepository).save(traineeEntity);
    }

    @Test
    void givenEmptyTrainerList_whenUpdateTrainers_thenClearsAndSaves() {
        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
        traineeEntity.getTrainers().add(trainerEntity(1L, "t1"));
        when(traineeRepository.findWithTrainersByUsername("u")).thenReturn(Optional.of(traineeEntity));

        traineeService.updateTrainersOfTrainee("u", Collections.emptyList());

        assertTrue(traineeEntity.getTrainers().isEmpty());
        verify(traineeRepository).save(traineeEntity);
        verifyNoInteractions(trainerRepository);
    }

    @Test
    void givenNullTrainerList_whenUpdateTrainers_thenClearsAndSaves() {
        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
        traineeEntity.getTrainers().add(trainerEntity(1L, "t1"));
        when(traineeRepository.findWithTrainersByUsername("u")).thenReturn(Optional.of(traineeEntity));

        traineeService.updateTrainersOfTrainee("u", null);

        assertTrue(traineeEntity.getTrainers().isEmpty());
        verify(traineeRepository).save(traineeEntity);
        verifyNoInteractions(trainerRepository);
    }

    @Test
    void givenMissingTrainer_whenUpdateTrainers_thenThrows() {
        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
        when(traineeRepository.findWithTrainersByUsername("u")).thenReturn(Optional.of(traineeEntity));
        when(trainerRepository.findByUsername("t1")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> traineeService.updateTrainersOfTrainee("u", List.of("t1")));
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void givenMissingTrainee_whenUpdateTrainers_thenThrows() {
        when(traineeRepository.findWithTrainersByUsername("x")).thenReturn(Optional.empty());

        assertThrows(TraineeNotFoundException.class,
                () -> traineeService.updateTrainersOfTrainee("x", List.of("t")));
    }

    @Test
    void givenUsername_whenFindNotAssignedTrainers_thenMapped() {
        TrainerEntity trainerEntity1 = trainerEntity(1L, "t1");
        TrainerEntity trainerEntity2 = trainerEntity(2L, "t2");

        when(trainerRepository.findNotAssignedToTrainee("u")).thenReturn(List.of(trainerEntity1, trainerEntity2));

        Trainer trainer1 = new Trainer();
        Trainer trainer2 = new Trainer();

        when(trainerMapper.mapTrainerEntityToTrainer(trainerEntity1)).thenReturn(trainer1);
        when(trainerMapper.mapTrainerEntityToTrainer(trainerEntity2)).thenReturn(trainer2);

        List<Trainer> result = traineeService.findNotAssignedTrainersToTrainee("u");

        assertEquals(2, result.size());
        assertSame(trainer1, result.get(0));
        assertSame(trainer2, result.get(1));
    }
}
