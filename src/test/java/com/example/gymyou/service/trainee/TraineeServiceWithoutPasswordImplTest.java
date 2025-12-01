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
//import com.example.gymyou.service.Mappers;
//import com.example.gymyou.util.UsernamePasswordService;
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
//class TraineeServiceWithoutPasswordImplTest {
//    @Mock
//    private TraineeRepository traineeRepository;
//    @Mock
//    private TrainerRepository trainerRepository;
//    @Mock
//    private UsernamePasswordService usernamePasswordService;
//    @Mock
//    private Mappers mappers;
//
//    private TraineeServiceWithoutPasswordImpl service;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        service = new TraineeServiceWithoutPasswordImpl(
//                traineeRepository, trainerRepository, usernamePasswordService, mappers
//        );
//    }
//
//    private TraineeEntity traineeEntity(String username, boolean active, LocalDate dateOfBirth, String address) {
//        TraineeEntity traineeEntity = new TraineeEntity();
//        traineeEntity.setId(1L);
//        traineeEntity.setFirstName("John");
//        traineeEntity.setLastName("Doe");
//        traineeEntity.setUsername(username);
//        traineeEntity.setPassword("oldPwd");
//        traineeEntity.setActive(active);
//        traineeEntity.setDateOfBirth(dateOfBirth);
//        traineeEntity.setAddress(address);
//        traineeEntity.setTrainers(new LinkedHashSet<>());
//        return traineeEntity;
//    }
//
//    private TrainerEntity trainerEntity(long id, String username, String first, String last) {
//        TrainerEntity trainerEntity = new TrainerEntity();
//        trainerEntity.setId(id);
//        trainerEntity.setUsername(username);
//        trainerEntity.setFirstName(first);
//        trainerEntity.setLastName(last);
//        return trainerEntity;
//    }
//
//    @Test
//    void givenValidInput_whenCreate_thenSavesAndMaps() {
//        String first = "John";
//        String last = "Doe";
//        LocalDate dateOfBirth = LocalDate.of(1990, 1, 2);
//        String address = "address";
//
//        when(usernamePasswordService.generateUsername(first, last)).thenReturn("John.Doe");
//        when(usernamePasswordService.generatePassword()).thenReturn("pwd123");
//
//        ArgumentCaptor<TraineeEntity> argumentCaptor = ArgumentCaptor.forClass(TraineeEntity.class);
//        when(traineeRepository.save(any(TraineeEntity.class))).thenAnswer(inv -> {
//            TraineeEntity traineeEntity = inv.getArgument(0);
//            traineeEntity.setId(42L);
//            return traineeEntity;
//        });
//
//        Trainee trainee = new Trainee();
//        trainee.setUsername("John.Doe");
//        trainee.setPassword("pwd123");
//        when(mappers.mapTraineeEntityToTrainee(any(TraineeEntity.class))).thenReturn(trainee);
//
//        Trainee result = service.create(first, last, dateOfBirth, address);
//
//        verify(usernamePasswordService).generateUsername(first, last);
//        verify(usernamePasswordService).generatePassword();
//        verify(traineeRepository).save(argumentCaptor.capture());
//        TraineeEntity saved = argumentCaptor.getValue();
//        assertEquals(first, saved.getFirstName());
//        assertEquals(last, saved.getLastName());
//        assertEquals("John.Doe", saved.getUsername());
//        assertEquals("pwd123", saved.getPassword());
//        assertTrue(saved.isActive());
//        assertEquals(dateOfBirth, saved.getDateOfBirth());
//        assertEquals(address, saved.getAddress());
//
//        assertSame(trainee, result);
//        verify(mappers).mapTraineeEntityToTrainee(saved);
//    }
//
//    @Test
//    void givenExistingTrainee_whenSelectByUsername_thenReturnsMapped() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.of(1990, 1, 1), "A");
//        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));
//
//        Trainee trainee = new Trainee();
//        when(mappers.mapTraineeEntityToTrainee(traineeEntity)).thenReturn(trainee);
//
//        Trainee result = service.getTraineeByUsername("John.Doe");
//
//        assertSame(trainee, result);
//        verify(traineeRepository).findByUsername("John.Doe");
//        verify(mappers).mapTraineeEntityToTrainee(traineeEntity);
//    }
//
//    @Test
//    void givenMissingTrainee_whenSelectByUsername_thenThrowsNotFound() {
//        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());
//        assertThrows(TraineeNotFoundException.class, () -> service.getTraineeByUsername("missing"));
//    }
//
//    @Test
//    void givenExistingTrainee_whenUpdateAllFields_thenPersistsChanges() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.of(1990, 1, 1), "Old");
//        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));
//
//        when(traineeRepository.save(any(TraineeEntity.class))).thenAnswer(inv -> inv.getArgument(0));
//        Trainee trainee = new Trainee();
//        when(mappers.mapTraineeEntityToTrainee(any(TraineeEntity.class))).thenReturn(trainee);
//
//        Trainee result = service.update("John.Doe",
//                LocalDate.of(2000, 12, 31), "New Address", false);
//
//        assertFalse(traineeEntity.isActive());
//        assertEquals(LocalDate.of(2000, 12, 31), traineeEntity.getDateOfBirth());
//        assertEquals("New Address", traineeEntity.getAddress());
//        assertSame(trainee, result);
//    }
//
//    @Test
//    void givenNullFields_whenUpdate_thenKeepExistingValues() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.of(1990, 1, 1), "Old");
//        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));
//        when(traineeRepository.save(any(TraineeEntity.class))).thenAnswer(inv -> inv.getArgument(0));
//        when(mappers.mapTraineeEntityToTrainee(any(TraineeEntity.class))).thenReturn(new Trainee());
//
//        service.update("John.Doe", null, null, null);
//
//        assertTrue(traineeEntity.isActive());
//        assertEquals(LocalDate.of(1990, 1, 1), traineeEntity.getDateOfBirth());
//        assertEquals("Old", traineeEntity.getAddress());
//    }
//
//    @Test
//    void givenMissingTrainee_whenUpdate_thenThrowsNotFound() {
//        when(traineeRepository.findByUsername("x")).thenReturn(Optional.empty());
//        assertThrows(TraineeNotFoundException.class,
//                () -> service.update("x", LocalDate.now(), "A", true));
//    }
//
//    @Test
//    void givenExistingTrainee_whenChangePassword_thenNewPasswordSaved() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.now(), "A");
//        traineeEntity.setPassword("old");
//        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));
//        when(usernamePasswordService.generatePassword()).thenReturn("newPwd");
//
//        service.changePassword("John.Doe");
//
//        assertEquals("newPwd", traineeEntity.getPassword());
//        verify(traineeRepository).save(traineeEntity);
//    }
//
//    @Test
//    void givenMissingTrainee_whenChangePassword_thenThrowsNotFound() {
//        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());
//        assertThrows(TraineeNotFoundException.class, () -> service.changePassword("missing"));
//    }
//
//    @Test
//    void givenInactiveTrainee_whenActivate_thenBecomesActive() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", false, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));
//
//        service.activate("John.Doe");
//
//        assertTrue(traineeEntity.isActive());
//        verify(traineeRepository).save(traineeEntity);
//    }
//
//    @Test
//    void givenActiveTrainee_whenActivate_thenThrowsIllegalState() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));
//
//        assertThrows(IllegalStateException.class, () -> service.activate("John.Doe"));
//        verify(traineeRepository, never()).save(any());
//    }
//
//    @Test
//    void givenActiveTrainee_whenDeactivate_thenBecomesInactive() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));
//
//        service.deactivate("John.Doe");
//
//        assertFalse(traineeEntity.isActive());
//        verify(traineeRepository).save(traineeEntity);
//    }
//
//    @Test
//    void givenInactiveTrainee_whenDeactivate_thenThrowsIllegalState() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", false, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));
//
//        assertThrows(IllegalStateException.class, () -> service.deactivate("John.Doe"));
//        verify(traineeRepository, never()).save(any());
//    }
//
//    @Test
//    void givenExistingTrainee_whenDeleteByUsername_thenDeleted() {
//        TraineeEntity traineeEntity = traineeEntity("John.Doe", true, LocalDate.now(), "A");
//        when(traineeRepository.findByUsername("John.Doe")).thenReturn(Optional.of(traineeEntity));
//
//        service.deleteByUsername("John.Doe");
//
//        verify(traineeRepository).delete(traineeEntity);
//    }
//
//    @Test
//    void givenMissingTrainee_whenDeleteByUsername_thenThrowsNotFound() {
//        when(traineeRepository.findByUsername("missing")).thenReturn(Optional.empty());
//        assertThrows(TraineeNotFoundException.class, () -> service.deleteByUsername("missing"));
//        verify(traineeRepository, never()).delete(any());
//    }
//
//    @Test
//    void givenValidTrainers_whenUpdateTrainers_thenReplacesSet() {
//        TraineeEntity traineeEntity = traineeEntity("trainee.u", true, LocalDate.now(), "A");
//        traineeEntity.setTrainers(new LinkedHashSet<>(List.of(trainerEntity(10L, "old.trainerEntity", "Old", "trainerEntity"))));
//        when(traineeRepository.findWithTrainersByUsername("trainee.u")).thenReturn(Optional.of(traineeEntity));
//
//        TrainerEntity traineeEntity1 = trainerEntity(1L, "t1", "A", "A");
//        TrainerEntity traineeEntity2 = trainerEntity(2L, "t2", "B", "B");
//        when(trainerRepository.findByUsername("t1")).thenReturn(Optional.of(traineeEntity1));
//        when(trainerRepository.findByUsername("t2")).thenReturn(Optional.of(traineeEntity2));
//
//        service.updateTrainersOfTrainee("trainee.u", List.of("t1", "t2"));
//
//        assertEquals(Set.of(traineeEntity1, traineeEntity2), traineeEntity.getTrainers());
//        verify(traineeRepository).save(traineeEntity);
//    }
//
//    @Test
//    void givenEmptyTrainerList_whenUpdateTrainers_thenClearsSet() {
//        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
//        traineeEntity.setTrainers(new LinkedHashSet<>(List.of(trainerEntity(1L, "x", "X", "X"))));
//        when(traineeRepository.findWithTrainersByUsername("u")).thenReturn(Optional.of(traineeEntity));
//
//        service.updateTrainersOfTrainee("u", Collections.emptyList());
//
//        assertTrue(traineeEntity.getTrainers().isEmpty());
//        verify(traineeRepository).save(traineeEntity);
//    }
//
//    @Test
//    void givenMissingTrainee_whenUpdateTrainers_thenThrowsNotFound() {
//        when(traineeRepository.findWithTrainersByUsername("missing")).thenReturn(Optional.empty());
//        assertThrows(TraineeNotFoundException.class,
//                () -> service.updateTrainersOfTrainee("missing", List.of("t1")));
//        verify(trainerRepository, never()).findByUsername(any());
//        verify(traineeRepository, never()).save(any());
//    }
//
//    @Test
//    void givenMissingTrainer_whenUpdateTrainers_thenThrowsNotFound() {
//        TraineeEntity traineeEntity = traineeEntity("u", true, LocalDate.now(), "A");
//        when(traineeRepository.findWithTrainersByUsername("u")).thenReturn(Optional.of(traineeEntity));
//        when(trainerRepository.findByUsername("t1")).thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> service.updateTrainersOfTrainee("u", List.of("t1")));
//        verify(traineeRepository, never()).save(any());
//    }
//
//    @Test
//    void givenUsername_whenFindNotAssignedTrainers_thenMapsEntities() {
//        TrainerEntity traineeEntity1 = trainerEntity(1L, "t1", "A", "B");
//        TrainerEntity traineeEntity2 = trainerEntity(2L, "t2", "C", "D");
//        when(trainerRepository.findNotAssignedToTrainee("trainee.u")).thenReturn(List.of(traineeEntity1, traineeEntity2));
//
//        Trainer m1 = new Trainer();
//        Trainer m2 = new Trainer();
//        when(mappers.mapTrainerEntityToTrainer(traineeEntity1)).thenReturn(m1);
//        when(mappers.mapTrainerEntityToTrainer(traineeEntity2)).thenReturn(m2);
//
//        List<Trainer> result = service.findNotAssignedTrainersToTrainee("trainee.u");
//
//        assertEquals(2, result.size());
//        assertSame(m1, result.get(0));
//        assertSame(m2, result.get(1));
//        verify(mappers).mapTrainerEntityToTrainer(traineeEntity1);
//        verify(mappers).mapTrainerEntityToTrainer(traineeEntity2);
//    }
//}
