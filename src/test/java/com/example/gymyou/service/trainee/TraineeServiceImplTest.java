//package com.example.gymyou.service.trainee;
//
//import com.example.gymyou.entity.TraineeEntity;
//import com.example.gymyou.entity.TrainerEntity;
//import com.example.gymyou.exception.TraineeNotFoundException;
//import com.example.gymyou.exception.TrainerNotFoundException;
//import com.example.gymyou.model.Trainee;
//import com.example.gymyou.model.Trainer;
//import com.example.gymyou.repository.TraineeRepository;
//import com.example.gymyou.repository.TrainerRepository;
//import com.example.gymyou.service.mappers.trainee.TraineeEntityToTraineeMapper;
//import com.example.gymyou.service.mappers.trainer.TrainerEntityToTrainerMapper;
//import com.example.gymyou.service.users.UserService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.*;
//
//import java.time.LocalDate;
//import java.util.*;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class TraineeServiceImplTest {
//
//    @Mock
//    private GymyouMetrics metrics;
//
//    @Mock
//    private TraineeRepository traineeRepository;
//
//    @Mock
//    private TrainerRepository trainerRepository;
//
//    @Mock
//    private UserService userService;
//
//    @Mock
//    private TraineeEntityToTraineeMapper traineeMapper;
//
//    @Mock
//    private TrainerEntityToTrainerMapper trainerMapper;
//
//    private TraineeServiceImpl traineeService;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        traineeService = new TraineeServiceImpl(
//                metrics,
//                traineeRepository,
//                trainerRepository,
//                userService,
//                traineeMapper,
//                trainerMapper
//        );
//    }
//
//    private TraineeEntity traineeEntity(String username, boolean active, LocalDate dateOfBirth, String address) {
//        TraineeEntity traineeEntity = new TraineeEntity();
//        traineeEntity.setId(10L);
//        traineeEntity.setFirstName("John");
//        traineeEntity.setLastName("Doe");
//        traineeEntity.setUsername(username);
//        traineeEntity.setPassword("pwd");
//        traineeEntity.setActive(active);
//        traineeEntity.setDateOfBirth(dateOfBirth);
//        traineeEntity.setAddress(address);
//        traineeEntity.setTrainers(new LinkedHashSet<>());
//        return traineeEntity;
//    }
//
//    private TrainerEntity trainerEntity(long id, String username) {
//        TrainerEntity trainerEntity = new TrainerEntity();
//        trainerEntity.setId(id);
//        trainerEntity.setUsername(username);
//        trainerEntity.setFirstName("F");
//        trainerEntity.setLastName("L");
//        return trainerEntity;
//    }
//
//    @Test
//    void givenValidInput_whenCreate_thenSavesAndMaps() {
//        String firstName = "John";
//        String lastName = "Doe";
//        LocalDate dateOfBirth = LocalDate.of(1990, 1, 1);
//        String address = "Addr";
//
//        when(userService.generateUsername(firstName, lastName)).thenReturn("John.Doe");
//        when(userService.generatePassword()).thenReturn("pwd123");
//
//        when(traineeRepository.save(any())).thenAnswer(inv -> {
//            TraineeEntity savedTraineeEntity = inv.getArgument(0);
//            savedTraineeEntity.setId(100L);
//            return savedTraineeEntity;
//        });
//
//        Trainee mappedTrainee = new Trainee();
//        when(traineeMapper.mapTraineeEntityToTrainee(any())).thenReturn(mappedTrainee);
//
//        Trainee result = traineeService.create(firstName, lastName, dateOfBirth, address);
//
//        verify(userService).generateUsername(firstName, lastName);
//        verify(userService).generatePassword();
//        verify(traineeRepository).save(any());
//        verify(traineeMapper).mapTraineeEntityToTrainee(any());
//
//        assertSame(mappedTrainee, result);
//    }
//
//    @Test
//    void givenExistingTrainee_whenSelectByUsername_thenReturnsMapped() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("John.Doe"))
//                .thenReturn(Optional.of(traineeEntity));
//
//        Trainee mappedTrainee = new Trainee();
//        when(traineeMapper.mapTraineeEntityToTrainee(traineeEntity)).thenReturn(mappedTrainee);
//
//        Trainee result = traineeService.getTraineeByUsername("John.Doe");
//
//        assertSame(mappedTrainee, result);
//        verify(traineeRepository).findByUsername("John.Doe");
//        verify(traineeMapper).mapTraineeEntityToTrainee(traineeEntity);
//    }
//
//    @Test
//    void givenMissingTrainee_whenSelectByUsername_thenThrows() {
//        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());
//        assertThrows(TraineeNotFoundException.class,
//                () -> traineeService.getTraineeByUsername("missing"));
//    }
//
//    @Test
//    void givenExistingTrainee_whenUpdate_thenFieldsUpdated() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.of(1990, 1, 1), "Old");
//        when(traineeRepository.findByUsername("John.Doe"))
//                .thenReturn(Optional.of(traineeEntity));
//        when(traineeRepository.save(traineeEntity)).thenReturn(traineeEntity);
//
//        Trainee mappedTrainee = new Trainee();
//        when(traineeMapper.mapTraineeEntityToTrainee(traineeEntity)).thenReturn(mappedTrainee);
//
//        Trainee result = traineeService.update(
//                "John.Doe",
//                LocalDate.of(2000, 12, 12),
//                "New",
//                false
//        );
//
//        assertEquals(LocalDate.of(2000, 12, 12), traineeEntity.getDateOfBirth());
//        assertEquals("New", traineeEntity.getAddress());
//        assertFalse(traineeEntity.isActive());
//        assertSame(mappedTrainee, result);
//    }
//
//    @Test
//    void givenMissingTrainee_whenUpdate_thenThrows() {
//        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());
//        assertThrows(TraineeNotFoundException.class, () ->
//                traineeService.update("missing", LocalDate.now(), "A", true));
//    }
//
//    @Test
//    void givenInactiveTrainee_whenActivate_thenBecomesActive() {
//        TraineeEntity traineeEntity = traineeEntity("u", false, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("u")).thenReturn(Optional.of(traineeEntity));
//
//        traineeService.activate("u");
//
//        assertTrue(traineeEntity.isActive());
//        verify(traineeRepository).save(traineeEntity);
//    }
//
//    @Test
//    void givenActiveTrainee_whenActivate_thenThrows() {
//        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("u")).thenReturn(Optional.of(traineeEntity));
//
//        assertThrows(IllegalStateException.class, () -> traineeService.activate("u"));
//        verify(traineeRepository, never()).save(any());
//    }
//
//    @Test
//    void givenActiveTrainee_whenDeactivate_thenBecomesInactive() {
//        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("u")).thenReturn(Optional.of(traineeEntity));
//
//        traineeService.deactivate("u");
//
//        assertFalse(traineeEntity.isActive());
//        verify(traineeRepository).save(traineeEntity);
//    }
//
//    @Test
//    void givenInactiveTrainee_whenDeactivate_thenThrows() {
//        TraineeEntity traineeEntity = traineeEntity("u", false, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("u")).thenReturn(Optional.of(traineeEntity));
//
//        assertThrows(IllegalStateException.class, () -> traineeService.deactivate("u"));
//        verify(traineeRepository, never()).save(any());
//    }
//
//    @Test
//    void givenExistingTrainee_whenDelete_thenRemoved() {
//        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("u")).thenReturn(Optional.of(traineeEntity));
//
//        traineeService.deleteByUsername("u");
//
//        verify(traineeRepository).delete(traineeEntity);
//    }
//
//    @Test
//    void givenMissingTrainee_whenDelete_thenThrows() {
//        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());
//        assertThrows(TraineeNotFoundException.class,
//                () -> traineeService.deleteByUsername("missing"));
//    }
//
//    @Test
//    void givenValidTrainers_whenUpdateTrainers_thenUpdated() {
//        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
//        when(traineeRepository.findWithTrainersByUsername("u")).thenReturn(Optional.of(traineeEntity));
//
//        TrainerEntity traineeEntity1 = trainerEntity(1L, "t1");
//        TrainerEntity traineeEntity2 = trainerEntity(2L, "t2");
//
//        when(trainerRepository.findByUsername("t1")).thenReturn(Optional.of(traineeEntity1));
//        when(trainerRepository.findByUsername("t2")).thenReturn(Optional.of(traineeEntity2));
//
//        traineeService.updateTrainersOfTrainee("u", List.of("t1", "t2"));
//
//        assertEquals(Set.of(traineeEntity1, traineeEntity2), traineeEntity.getTrainers());
//        verify(traineeRepository).save(traineeEntity);
//    }
//
//    @Test
//    void givenMissingTrainer_whenUpdateTrainers_thenThrows() {
//        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
//        when(traineeRepository.findWithTrainersByUsername("u")).thenReturn(Optional.of(traineeEntity));
//        when(trainerRepository.findByUsername("t1")).thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> traineeService.updateTrainersOfTrainee("u", List.of("t1")));
//        verify(traineeRepository, never()).save(any());
//    }
//
//    @Test
//    void givenMissingTrainee_whenUpdateTrainers_thenThrows() {
//        when(traineeRepository.findWithTrainersByUsername("x"))
//                .thenReturn(Optional.empty());
//
//        assertThrows(TraineeNotFoundException.class,
//                () -> traineeService.updateTrainersOfTrainee("x", List.of("t")));
//    }
//
//    @Test
//    void givenUsername_whenFindNotAssignedTrainers_thenMapped() {
//        TrainerEntity traineeEntity1 = trainerEntity(1L, "t1");
//        TrainerEntity traineeEntity2 = trainerEntity(2L, "t2");
//
//        when(trainerRepository.findNotAssignedToTrainee("u"))
//                .thenReturn(List.of(traineeEntity1, traineeEntity2));
//
//        Trainer mappedTrainer1 = new Trainer();
//        Trainer mappedTrainer2 = new Trainer();
//
//        when(trainerMapper.mapTrainerEntityToTrainer(traineeEntity1)).thenReturn(mappedTrainer1);
//        when(trainerMapper.mapTrainerEntityToTrainer(traineeEntity2)).thenReturn(mappedTrainer2);
//
//        List<Trainer> result = traineeService.findNotAssignedTrainersToTrainee("u");
//
//        assertEquals(2, result.size());
//        assertSame(mappedTrainer1, result.get(0));
//        assertSame(mappedTrainer2, result.get(1));
//    }
//}
