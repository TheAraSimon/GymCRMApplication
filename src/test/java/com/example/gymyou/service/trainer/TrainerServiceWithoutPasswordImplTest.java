//package com.example.gymyou.service.trainer;
//
//import com.example.gymyou.entity.TrainerEntity;
//import com.example.gymyou.exception.TrainerNotFoundException;
//import com.example.gymyou.model.Trainer;
//import com.example.gymyou.model.TrainingTypeName;
//import com.example.gymyou.repository.TrainerRepository;
//import com.example.gymyou.service.Mappers;
//import com.example.gymyou.util.UsernamePasswordService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.ArgumentCaptor;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//
//import java.util.Optional;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class TrainerServiceWithoutPasswordImplTest {
//    @Mock
//    private TrainerRepository trainerRepository;
//    @Mock
//    private UsernamePasswordService usernamePasswordService;
//    @Mock
//    private Mappers mappers;
//    private TrainerServiceWithoutPasswordImpl service;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        service = new TrainerServiceWithoutPasswordImpl(
//                trainerRepository,
//                usernamePasswordService,
//                mappers
//        );
//    }
//
//    private TrainerEntity trainerEntity(boolean active) {
//        TrainerEntity trainerEntity = new TrainerEntity();
//        trainerEntity.setId(1L);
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
//        when(usernamePasswordService.generateUsername(firstName, lastName)).thenReturn("Alex.Ronaldo");
//        when(usernamePasswordService.generatePassword()).thenReturn("pwd123");
//
//        ArgumentCaptor<TrainerEntity> trainerCaptor = ArgumentCaptor.forClass(TrainerEntity.class);
//        when(trainerRepository.save(any(TrainerEntity.class))).thenAnswer(inv -> {
//            TrainerEntity entity = inv.getArgument(0);
//            entity.setId(42L);
//            return entity;
//        });
//
//        Trainer mappedTrainer = new Trainer();
//        mappedTrainer.setUsername("Alex.Ronaldo");
//        mappedTrainer.setPassword("pwd123");
//        when(mappers.mapTrainerEntityToTrainer(any(TrainerEntity.class))).thenReturn(mappedTrainer);
//
//        Trainer result = service.create(firstName, lastName, specialization);
//
//        verify(usernamePasswordService).generateUsername(firstName, lastName);
//        verify(usernamePasswordService).generatePassword();
//        verify(trainerRepository).save(trainerCaptor.capture());
//
//        TrainerEntity saved = trainerCaptor.getValue();
//        assertEquals(firstName, saved.getFirstName());
//        assertEquals(lastName, saved.getLastName());
//        assertEquals("Alex.Ronaldo", saved.getUsername());
//        assertEquals("pwd123", saved.getPassword());
//        assertTrue(saved.isActive());
//        assertEquals(specialization, saved.getSpecialization());
//
//        assertSame(mappedTrainer, result);
//        verify(mappers).mapTrainerEntityToTrainer(saved);
//    }
//
//    @Test
//    void givenExistingTrainer_whenSelectByUsername_thenReturnsMappedTrainer() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//
//        Trainer mappedTrainer = new Trainer();
//        when(mappers.mapTrainerEntityToTrainer(trainerEntity)).thenReturn(mappedTrainer);
//
//        Trainer result = service.getTrainerByUsername("Alex.Ronaldo");
//
//        assertSame(mappedTrainer, result);
//        verify(trainerRepository).findByUsername("Alex.Ronaldo");
//        verify(mappers).mapTrainerEntityToTrainer(trainerEntity);
//    }
//
//    @Test
//    void givenMissingTrainer_whenSelectByUsername_thenThrowsNotFound() {
//        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> service.getTrainerByUsername("missing"));
//
//        verify(mappers, never()).mapTrainerEntityToTrainer(any());
//    }
//
//    @Test
//    void givenExistingTrainer_whenUpdateAllFields_thenPersistsChangesAndMaps() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//
//        when(trainerRepository.save(any(TrainerEntity.class)))
//                .thenAnswer(inv -> inv.getArgument(0));
//
//        Trainer mappedTrainer = new Trainer();
//        when(mappers.mapTrainerEntityToTrainer(any(TrainerEntity.class)))
//                .thenReturn(mappedTrainer);
//
//        Trainer result = service.update("Alex.Ronaldo", TrainingTypeName.FITNESS, false);
//
//        assertFalse(trainerEntity.isActive());
//        assertEquals(TrainingTypeName.FITNESS, trainerEntity.getSpecialization());
//        assertSame(mappedTrainer, result);
//
//        verify(trainerRepository).findByUsername("Alex.Ronaldo");
//        verify(trainerRepository).save(trainerEntity);
//        verify(mappers).mapTrainerEntityToTrainer(trainerEntity);
//    }
//
//    @Test
//    void givenNullParams_whenUpdate_thenKeepsExistingValues() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//
//        when(trainerRepository.save(any(TrainerEntity.class)))
//                .thenAnswer(inv -> inv.getArgument(0));
//        when(mappers.mapTrainerEntityToTrainer(any(TrainerEntity.class)))
//                .thenReturn(new Trainer());
//
//        service.update("Alex.Ronaldo", null, null);
//
//        assertTrue(trainerEntity.isActive());
//        assertEquals(TrainingTypeName.FITNESS, trainerEntity.getSpecialization());
//    }
//
//    @Test
//    void givenMissingTrainer_whenUpdate_thenThrowsNotFound() {
//        when(trainerRepository.findByUsername("missing"))
//                .thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> service.update("missing", TrainingTypeName.FITNESS, true));
//
//        verify(trainerRepository, never()).save(any());
//        verify(mappers, never()).mapTrainerEntityToTrainer(any());
//    }
//
//    @Test
//    void givenExistingTrainer_whenChangePassword_thenNewPasswordIsSaved() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//        trainerEntity.setPassword("old");
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//        when(usernamePasswordService.generatePassword())
//                .thenReturn("newPwd");
//
//        service.changePassword("Alex.Ronaldo");
//
//        assertEquals("newPwd", trainerEntity.getPassword());
//        verify(trainerRepository).save(trainerEntity);
//    }
//
//    @Test
//    void givenMissingTrainer_whenChangePassword_thenThrowsNotFound() {
//        when(trainerRepository.findByUsername("missing"))
//                .thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> service.changePassword("missing"));
//
//        verify(trainerRepository, never()).save(any());
//    }
//
//    @Test
//    void givenInactiveTrainer_whenActivate_thenBecomesActiveAndSaved() {
//        TrainerEntity trainerEntity = trainerEntity(false);
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//
//        service.activate("Alex.Ronaldo");
//
//        assertTrue(trainerEntity.isActive());
//        verify(trainerRepository).save(trainerEntity);
//    }
//
//    @Test
//    void givenActiveTrainer_whenActivate_thenThrowsIllegalState() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//
//        assertThrows(IllegalStateException.class,
//                () -> service.activate("Alex.Ronaldo"));
//
//        verify(trainerRepository, never()).save(any());
//    }
//
//    @Test
//    void givenMissingTrainer_whenActivate_thenThrowsNotFound() {
//        when(trainerRepository.findByUsername("missing"))
//                .thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> service.activate("missing"));
//
//        verify(trainerRepository, never()).save(any());
//    }
//
//    @Test
//    void givenActiveTrainer_whenDeactivate_thenBecomesInactiveAndSaved() {
//        TrainerEntity trainerEntity = trainerEntity(true);
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//
//        service.deactivate("Alex.Ronaldo");
//
//        assertFalse(trainerEntity.isActive());
//        verify(trainerRepository).save(trainerEntity);
//    }
//
//    @Test
//    void givenInactiveTrainer_whenDeactivate_thenThrowsIllegalState() {
//        TrainerEntity trainerEntity = trainerEntity(false);
//        when(trainerRepository.findByUsername("Alex.Ronaldo"))
//                .thenReturn(Optional.of(trainerEntity));
//
//        assertThrows(IllegalStateException.class,
//                () -> service.deactivate("Alex.Ronaldo"));
//
//        verify(trainerRepository, never()).save(any());
//    }
//
//    @Test
//    void givenMissingTrainer_whenDeactivate_thenThrowsNotFound() {
//        when(trainerRepository.findByUsername("missing"))
//                .thenReturn(Optional.empty());
//
//        assertThrows(TrainerNotFoundException.class,
//                () -> service.deactivate("missing"));
//
//        verify(trainerRepository, never()).save(any());
//    }
//}
