//package com.example.gymyou.service.trainer;
//
//import com.example.gymyou.entity.TrainerEntity;
//import com.example.gymyou.exception.TrainerNotFoundException;
//import com.example.gymyou.model.Trainer;
//import com.example.gymyou.model.TrainingTypeName;
//import com.example.gymyou.repository.TrainerRepository;
//import com.example.gymyou.service.mappers.trainee.TraineeEntityToTraineeMapper;
//import com.example.gymyou.service.mappers.trainer.TrainerEntityToTrainerMapper;
//import com.example.gymyou.service.users.UserService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.*;
//
//import java.util.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class TrainerServiceImplTest {
//
//    @Mock
//    private GymyouMetrics metrics;
//
//    @Mock
//    private TrainerRepository trainerRepository;
//
//    @Mock
//    private UserService userService;
//
//    @Mock
//    private TrainerEntityToTrainerMapper trainerMapper;
//
//    @Mock
//    private TraineeEntityToTraineeMapper traineeMapper;
//
//    private TrainerServiceImpl trainerService;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        trainerService = new TrainerServiceImpl(
//                metrics,
//                trainerRepository,
//                userService,
//                trainerMapper,
//                traineeMapper
//        );
//    }
//
//    private TrainerEntity trainerEntity(boolean active) {
//        TrainerEntity trainerEntity = new TrainerEntity();
//        trainerEntity.setId(10L);
//        trainerEntity.setFirstName("Alex");
//        trainerEntity.setLastName("Ronaldo");
//        trainerEntity.setUsername("Alex.Ronaldo");
//        trainerEntity.setPassword("oldPwd");
//        trainerEntity.setActive(active);
//        trainerEntity.setSpecialization(TrainingTypeName.FITNESS);
//        return trainerEntity;
//    }
//
//    @Test
//    void givenValidInput_whenCreate_thenSavesAndMaps() {
//        String firstName = "Alex";
//        String lastName = "Ronaldo";
//        TrainingTypeName specialization = TrainingTypeName.FITNESS;
//
//        when(userService.generateUsername(firstName, lastName)).thenReturn("Alex.Ronaldo");
//        when(userService.generatePassword()).thenReturn("pwd123");
//
//        when(trainerRepository.save(any())).thenAnswer(invocation -> {
//            TrainerEntity trainerEntity = invocation.getArgument(0);
//            trainerEntity.setId(100L);
//            return trainerEntity;
//        });
//
//        Trainer mappedTrainer = new Trainer();
//        when(trainerMapper.mapTrainerEntityToTrainer(any())).thenReturn(mappedTrainer);
//
//        Trainer result = trainerService.create(firstName, lastName, specialization);
//
//        verify(userService).generateUsername(firstName, lastName);
//        verify(userService).generatePassword();
//        verify(trainerRepository).save(any());
//        verify(trainerMapper).mapTrainerEntityToTrainer(any());
//
//        assertSame(mappedTrainer, result);
//    }
//
//    @Test
//    void givenExistingTrainer_whenSelectByUsername_thenReturnsMapped() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//
//        Trainer mappedTrainer = new Trainer();
//        when(trainerMapper.mapTrainerEntityToTrainer(trainerEntity)).thenReturn(mappedTrainer);
//
//        Trainer result = trainerService.getTrainerByUsername("Alex.Ronaldo");
//
//        assertSame(mappedTrainer, result);
//        verify(trainerRepository).findByUsername("Alex.Ronaldo");
//        verify(trainerMapper).mapTrainerEntityToTrainer(trainerEntity);
//    }
//
//    @Test
//    void givenMissingTrainer_whenSelectByUsername_thenThrowsNotFound() {
//        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());
//        assertThrows(TrainerNotFoundException.class,
//                () -> trainerService.getTrainerByUsername("missing"));
//    }
//
//    @Test
//    void givenMissingTrainer_whenGetTraineesList_thenThrows() {
//        when(trainerRepository.findWithTraineesByUsername("missing"))
//                .thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> trainerService.getTrainersTraineesList("missing"));
//    }
//
//    @Test
//    void givenExistingTrainer_whenUpdate_thenUpdatesFieldsAndMaps() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//        when(trainerRepository.save(trainerEntity)).thenReturn(trainerEntity);
//
//        Trainer mappedTrainer = new Trainer();
//        when(trainerMapper.mapTrainerEntityToTrainer(trainerEntity)).thenReturn(mappedTrainer);
//
//        Trainer result = trainerService.update("Alex.Ronaldo", TrainingTypeName.YOGA, false);
//
//        assertEquals(TrainingTypeName.YOGA, trainerEntity.getSpecialization());
//        assertFalse(trainerEntity.isActive());
//        assertSame(mappedTrainer, result);
//    }
//
//    @Test
//    void givenMissingTrainer_whenUpdate_thenThrowsNotFound() {
//        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> trainerService.update("missing", TrainingTypeName.FITNESS, true));
//    }
//
//    @Test
//    void givenNullParams_whenUpdate_thenKeepsExistingValues() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//        when(trainerRepository.save(trainerEntity)).thenReturn(trainerEntity);
//        when(trainerMapper.mapTrainerEntityToTrainer(any())).thenReturn(new Trainer());
//
//        trainerService.update("Alex.Ronaldo", null, null);
//
//        assertTrue(trainerEntity.isActive());
//        assertEquals(TrainingTypeName.FITNESS, trainerEntity.getSpecialization());
//    }
//
//    @Test
//    void givenInactiveTrainer_whenActivate_thenBecomesActive() {
//        TrainerEntity trainerEntity = trainerEntity(false);
//        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));
//
//        trainerService.activate("Alex.Ronaldo");
//
//        assertTrue(trainerEntity.isActive());
//        verify(trainerRepository).save(trainerEntity);
//    }
//
//    @Test
//    void givenActiveTrainer_whenActivate_thenThrows() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));
//
//        assertThrows(IllegalStateException.class,
//                () -> trainerService.activate("Alex.Ronaldo"));
//    }
//
//    @Test
//    void givenMissingTrainer_whenActivate_thenThrows() {
//        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> trainerService.activate("missing"));
//    }
//
//    @Test
//    void givenActiveTrainer_whenDeactivate_thenBecomesInactive() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));
//
//        trainerService.deactivate("Alex.Ronaldo");
//
//        assertFalse(trainerEntity.isActive());
//        verify(trainerRepository).save(trainerEntity);
//    }
//
//    @Test
//    void givenInactiveTrainer_whenDeactivate_thenThrows() {
//        TrainerEntity trainerEntity = trainerEntity(false);
//        when(trainerRepository.findByUsername("Alex.Ronaldo")).thenReturn(Optional.of(trainerEntity));
//
//        assertThrows(IllegalStateException.class,
//                () -> trainerService.deactivate("Alex.Ronaldo"));
//    }
//
//    @Test
//    void givenMissingTrainer_whenDeactivate_thenThrows() {
//        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> trainerService.deactivate("missing"));
//    }
//}
