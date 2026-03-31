package com.example.gymyou.unit.service.trainer;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.service.mappers.trainee.TraineeEntityToTraineeMapper;
import com.example.gymyou.service.mappers.trainer.TrainerEntityToTrainerMapper;
import com.example.gymyou.service.trainer.TrainerServiceImpl;
import com.example.gymyou.service.users.UserService;
import io.micrometer.core.instrument.Counter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrainerServiceImplTest {

    @Mock
    private Counter trainerRegistrationCounter;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private UserService userService;

    @Mock
    private TrainerEntityToTrainerMapper trainerMapper;

    @Mock
    private TraineeEntityToTraineeMapper traineeMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    private TrainerServiceImpl trainerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        trainerService = new TrainerServiceImpl(
                trainerRegistrationCounter,
                trainerRepository,
                userService,
                trainerMapper,
                traineeMapper,
                passwordEncoder
        );
    }

    private TrainerEntity trainerEntity(boolean active) {
        TrainerEntity trainerEntity = new TrainerEntity();
        trainerEntity.setId(10L);
        trainerEntity.setFirstName("Alex");
        trainerEntity.setLastName("Ronaldo");
        trainerEntity.setUsername("Alex.Ronaldo");
        trainerEntity.setPassword("oldPwd");
        trainerEntity.setActive(active);
        trainerEntity.setSpecialization(TrainingTypeName.FITNESS);
        trainerEntity.setTrainees(new LinkedHashSet<>());
        return trainerEntity;
    }

    private TraineeEntity traineeEntity(long id, String username) {
        TraineeEntity traineeEntity = new TraineeEntity();
        traineeEntity.setId(id);
        traineeEntity.setUsername(username);
        traineeEntity.setFirstName("F");
        traineeEntity.setLastName("L");
        return traineeEntity;
    }

    @Test
    void givenValidInput_whenCreate_thenSavesEncodesPasswordIncrementsCounterAndMaps() {
        String firstName = "Alex";
        String lastName = "Ronaldo";
        TrainingTypeName specialization = TrainingTypeName.FITNESS;

        when(userService.generateUsername(firstName, lastName)).thenReturn("Alex.Ronaldo");
        when(userService.generatePassword()).thenReturn("pwd123");
        when(passwordEncoder.encode("pwd123")).thenReturn("encodedPwd");

        when(trainerRepository.save(any(TrainerEntity.class))).thenAnswer(invocation -> {
            TrainerEntity saved = invocation.getArgument(0, TrainerEntity.class);
            saved.setId(100L);
            return saved;
        });

        Trainer trainer = new Trainer();
        when(trainerMapper.mapTrainerEntityToTrainer(any(TrainerEntity.class))).thenReturn(trainer);

        Trainer result = trainerService.create(firstName, lastName, specialization);

        assertSame(trainer, result);
        assertEquals("pwd123", result.getPassword(), "Service should return raw password in model (setPassword(rawPassword))");

        verify(userService).generateUsername(firstName, lastName);
        verify(userService).generatePassword();
        verify(passwordEncoder).encode("pwd123");
        verify(trainerRegistrationCounter).increment();

        ArgumentCaptor<TrainerEntity> captor = ArgumentCaptor.forClass(TrainerEntity.class);
        verify(trainerRepository).save(captor.capture());

        TrainerEntity toSave = captor.getValue();
        assertEquals(firstName, toSave.getFirstName());
        assertEquals(lastName, toSave.getLastName());
        assertEquals("Alex.Ronaldo", toSave.getUsername());
        assertEquals("encodedPwd", toSave.getPassword());
        assertTrue(toSave.isActive());
        assertEquals(specialization, toSave.getSpecialization());

        verify(trainerMapper).mapTrainerEntityToTrainer(any(TrainerEntity.class));
        verifyNoMoreInteractions(trainerRepository, trainerRegistrationCounter, passwordEncoder, userService, trainerMapper);
    }

    @Test
    void givenExistingTrainer_whenGetTrainerByUsername_thenReturnsMapped() {
        TrainerEntity trainerEntity = trainerEntity(true);
        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));

        Trainer trainer = new Trainer();
        when(trainerMapper.mapTrainerEntityToTrainer(trainerEntity)).thenReturn(trainer);

        Trainer result = trainerService.getTrainerByUsername("Alex.Ronaldo");

        assertSame(trainer, result);
        verify(trainerRepository).findByUsername("Alex.Ronaldo");
        verify(trainerMapper).mapTrainerEntityToTrainer(trainerEntity);
        verifyNoMoreInteractions(trainerRepository, trainerMapper);
    }

    @Test
    void givenMissingTrainer_whenGetTrainerByUsername_thenThrowsNotFound() {
        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> trainerService.getTrainerByUsername("missing"));

        verify(trainerRepository).findByUsername("missing");
        verifyNoMoreInteractions(trainerRepository);
    }

    @Test
    void givenExistingTrainer_whenGetTraineesList_thenMapsToModelSet() {
        TrainerEntity trainerEntity = trainerEntity(true);
        TraineeEntity traineeEntity1 = traineeEntity(1L, "t1");
        TraineeEntity traineeEntity2 = traineeEntity(2L, "t2");
        trainerEntity.getTrainees().add(traineeEntity1);
        trainerEntity.getTrainees().add(traineeEntity2);

        when(trainerRepository.findWithTraineesByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));

        Trainee trainee1 = new Trainee();
        trainee1.setUsername("t1");
        Trainee trainee2 = new Trainee();
        trainee2.setUsername("t2");
        when(traineeMapper.mapTraineeEntityToTrainee(traineeEntity1)).thenReturn(trainee1);
        when(traineeMapper.mapTraineeEntityToTrainee(traineeEntity2)).thenReturn(trainee2);

        Set<Trainee> result = trainerService.getTrainersTraineesList("Alex.Ronaldo");

        assertEquals(2, result.size());
        assertTrue(result.contains(trainee1));
        assertTrue(result.contains(trainee2));

        verify(trainerRepository).findWithTraineesByUsername("Alex.Ronaldo");
        verify(traineeMapper).mapTraineeEntityToTrainee(traineeEntity1);
        verify(traineeMapper).mapTraineeEntityToTrainee(traineeEntity2);
        verifyNoMoreInteractions(trainerRepository, traineeMapper);
    }

    @Test
    void givenMissingTrainer_whenGetTraineesList_thenThrowsNotFound() {
        when(trainerRepository.findWithTraineesByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> trainerService.getTrainersTraineesList("missing"));

        verify(trainerRepository).findWithTraineesByUsername("missing");
        verifyNoMoreInteractions(trainerRepository);
    }

    @Test
    void givenExistingTrainer_whenUpdate_thenUpdatesFieldsAndMaps() {
        TrainerEntity trainerEntity = trainerEntity(true);
        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));
        when(trainerRepository.save(trainerEntity)).thenReturn(trainerEntity);

        Trainer trainer = new Trainer();
        when(trainerMapper.mapTrainerEntityToTrainer(trainerEntity)).thenReturn(trainer);

        Trainer result = trainerService.update("Alex.Ronaldo", TrainingTypeName.YOGA, false);

        assertSame(trainer, result);
        assertEquals(TrainingTypeName.YOGA, trainerEntity.getSpecialization());
        assertFalse(trainerEntity.isActive());

        verify(trainerRepository).findByUsername("Alex.Ronaldo");
        verify(trainerRepository).save(trainerEntity);
        verify(trainerMapper).mapTrainerEntityToTrainer(trainerEntity);
    }

    @Test
    void givenNullParams_whenUpdate_thenKeepsExistingValues() {
        TrainerEntity trainerEntity = trainerEntity(true);
        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));
        when(trainerRepository.save(trainerEntity)).thenReturn(trainerEntity);
        when(trainerMapper.mapTrainerEntityToTrainer(trainerEntity)).thenReturn(new Trainer());

        trainerService.update("Alex.Ronaldo", null, null);

        assertTrue(trainerEntity.isActive());
        assertEquals(TrainingTypeName.FITNESS, trainerEntity.getSpecialization());
        verify(trainerRepository).save(trainerEntity);
    }

    @Test
    void givenMissingTrainer_whenUpdate_thenThrowsNotFound() {
        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> trainerService.update("missing", TrainingTypeName.FITNESS, true));

        verify(trainerRepository).findByUsername("missing");
        verifyNoMoreInteractions(trainerRepository);
    }

    @Test
    void givenInactiveTrainer_whenActivate_thenBecomesActiveAndSaved() {
        TrainerEntity trainerEntity = trainerEntity(false);
        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));

        trainerService.activate("Alex.Ronaldo");

        assertTrue(trainerEntity.isActive());
        verify(trainerRepository).save(trainerEntity);
    }

    @Test
    void givenActiveTrainer_whenActivate_thenThrowsAndNotSaved() {
        TrainerEntity trainerEntity = trainerEntity(true);
        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));

        assertThrows(IllegalStateException.class,
                () -> trainerService.activate("Alex.Ronaldo"));

        verify(trainerRepository, never()).save(any());
    }

    @Test
    void givenMissingTrainer_whenActivate_thenThrowsNotFound() {
        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> trainerService.activate("missing"));
    }

    @Test
    void givenActiveTrainer_whenDeactivate_thenBecomesInactiveAndSaved() {
        TrainerEntity trainerEntity = trainerEntity(true);
        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));

        trainerService.deactivate("Alex.Ronaldo");

        assertFalse(trainerEntity.isActive());
        verify(trainerRepository).save(trainerEntity);
    }

    @Test
    void givenInactiveTrainer_whenDeactivate_thenThrowsAndNotSaved() {
        TrainerEntity trainerEntity = trainerEntity(false);
        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));

        assertThrows(IllegalStateException.class,
                () -> trainerService.deactivate("Alex.Ronaldo"));

        verify(trainerRepository, never()).save(any());
    }

    @Test
    void givenMissingTrainer_whenDeactivate_thenThrowsNotFound() {
        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> trainerService.deactivate("missing"));
    }
}
