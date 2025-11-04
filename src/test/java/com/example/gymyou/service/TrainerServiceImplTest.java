package com.example.gymyou.service;

import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.exception.TrainingTypeNotFoundException;
import com.example.gymyou.exception.UserNotFoundException;
import com.example.gymyou.model.User;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingType;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.TrainingTypeRepository;
import com.example.gymyou.repository.UserRepository;
import com.example.gymyou.service.impl.TrainerServiceImpl;
import com.example.gymyou.util.UsernamePasswordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TrainerServiceImplTest {
    private TrainerRepository trainerRepository;
    private UserRepository userRepository;
    private TrainingTypeRepository trainingTypeRepository;
    private UsernamePasswordService usernamePasswordService;

    private TrainerServiceImpl service;

    @BeforeEach
    void setUp() {
        trainerRepository = mock(TrainerRepository.class);
        userRepository = mock(UserRepository.class);
        trainingTypeRepository = mock(TrainingTypeRepository.class);
        usernamePasswordService = mock(UsernamePasswordService.class);

        service = new TrainerServiceImpl(
                trainerRepository,
                userRepository,
                trainingTypeRepository,
                usernamePasswordService
        );
    }

    private static User user(Long id, String username, boolean active, String firstName, String lastName) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setActive(active);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        return user;
    }

    private static Trainer trainer(Long id, Long userId, Long specializationTypeId) {
        Trainer trainer = new Trainer();
        trainer.setId(id);
        trainer.setUserId(userId);
        trainer.setSpecializationTypeId(specializationTypeId);
        return trainer;
    }

    private static TrainingType type(Long id, TrainingTypeName name) {
        TrainingType trainingType = new TrainingType();
        trainingType.setId(id);
        trainingType.setTrainingTypeName(name);
        return trainingType;
    }
    
    @Test
    void create_createsUserAndTrainer_usesTrainingType_returnsSavedTrainer() {
        String first = "Alex";
        String last = "Ronaldo";
        TrainingTypeName trainingTypeName = TrainingTypeName.RESISTANCE;

        when(usernamePasswordService.generateUsername(first, last)).thenReturn("Alex.Ronaldo");
        when(usernamePasswordService.generatePassword()).thenReturn("pwd1234567");
        
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(50L);
            return user;
        });

        when(trainingTypeRepository.findByName(trainingTypeName)).thenReturn(Optional.of(type(7L, trainingTypeName)));

        when(trainerRepository.save(any(Trainer.class))).thenAnswer(invocation -> {
            Trainer trainer = invocation.getArgument(0);
            trainer.setId(300L);
            return trainer;
        });

        Trainer result = service.create(first, last, trainingTypeName);

        verify(usernamePasswordService).generateUsername(first, last);
        verify(usernamePasswordService).generatePassword();

        verify(userRepository).save(argThat(user -> {
            assertEquals(first, user.getFirstName());
            assertEquals(last, user.getLastName());
            assertEquals("Alex.Ronaldo", user.getUsername());
            assertEquals("pwd1234567", user.getPassword());
            assertTrue(user.isActive());
            assertEquals(50L, user.getId());
            return true;
        }));

        verify(trainingTypeRepository).findByName(trainingTypeName);

        verify(trainerRepository).save(argThat(trainer -> {
            assertEquals(50L, trainer.getUserId());
            assertEquals(7L, trainer.getSpecializationTypeId());
            return true;
        }));

        assertNotNull(result);
        assertEquals(300L, result.getId());
        assertEquals(50L, result.getUserId());
        assertEquals(7L, result.getSpecializationTypeId());
    }

    @Test
    void create_throwsTrainingTypeNotFound_whenTypeMissing() {
        String first = "Alex";
        String last = "Ronaldo";
        TrainingTypeName trainingTypeName = TrainingTypeName.ZUMBA;

        when(usernamePasswordService.generateUsername(first, last)).thenReturn("Alex.Ronaldo");
        when(usernamePasswordService.generatePassword()).thenReturn("pwd1234567");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(77L);
            return user;
        });
        when(trainingTypeRepository.findByName(trainingTypeName)).thenReturn(Optional.empty());

        assertThrows(TrainingTypeNotFoundException.class,
                () -> service.create(first, last, trainingTypeName));

        verify(trainerRepository, never()).save(any());
    }
    
    @Test
    void update_updatesActiveAndSpecialization_returnsUpdatedTrainer() {
        String username = "Alex.Ronaldo";
        boolean newActive = false;
        TrainingTypeName newTrainingTypeName = TrainingTypeName.FITNESS;

        User existingUser = user(5L, username, true, "Alex", "Ronaldo");
        Trainer existingTrainer = trainer(10L, 5L, 1L);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(existingUser));
        when(trainerRepository.findByUserId(5L)).thenReturn(Optional.of(existingTrainer));
        when(trainingTypeRepository.findByName(newTrainingTypeName)).thenReturn(Optional.of(type(77L,
                newTrainingTypeName)));

        when(userRepository.update(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(trainerRepository.update(any(Trainer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Trainer result = service.update(username, "IgnoredFirstName", "IgnoredLastName",
                newTrainingTypeName, newActive);

        verify(userRepository).update(argThat(user -> {
            assertEquals(5L, user.getId());
            assertEquals("Alex", user.getFirstName());
            assertEquals("Ronaldo", user.getLastName());
            assertFalse(user.isActive());
            return true;
        }));

        verify(trainerRepository).update(argThat(trainer -> {
            assertEquals(10L, trainer.getId());
            assertEquals(5L, trainer.getUserId());
            assertEquals(77L, trainer.getSpecializationTypeId());
            return true;
        }));

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertEquals(5L, result.getUserId());
        assertEquals(77L, result.getSpecializationTypeId());
    }

    @Test
    void update_throwsUserNotFound_whenUsernameMissing() {
        when(userRepository.findByUsername("NoName")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> service.update("NoName", "No", "Name",
                        TrainingTypeName.YOGA, true));

        verify(userRepository, never()).update(any());
        verify(trainerRepository, never()).findByUserId(anyLong());
        verify(trainerRepository, never()).update(any());
        verify(trainingTypeRepository, never()).findByName(any());
    }

    @Test
    void update_throwsTrainerNotFound_whenNoTrainerForUser() {
        String username = "Alex.Ronaldo";
        User user = user(5L, username, true, "Alex", "Ronaldo");
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(trainerRepository.findByUserId(5L)).thenReturn(Optional.empty());
        when(userRepository.update(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertThrows(TrainerNotFoundException.class,
                () -> service.update(username, "Firstname", "Lastname",
                        TrainingTypeName.STRETCHING, false));

        verify(userRepository).update(argThat(updated -> {
            assertEquals(5L, updated.getId());
            assertFalse(updated.isActive());
            assertEquals("Alex", updated.getFirstName());
            assertEquals("Ronaldo", updated.getLastName());
            return true;
        }));
        verify(trainingTypeRepository, never()).findByName(any());
        verify(trainerRepository, never()).update(any());
    }

    @Test
    void update_throwsTrainingTypeNotFound_whenTypeMissing() {
        String username = "Alex.Ronaldo";
        TrainingTypeName newTrainingTypeName = TrainingTypeName.YOGA;

        User existingUser = user(5L, username, true, "Alex", "Ronaldo");
        Trainer existingTrainer = trainer(10L, 5L, 1L);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(existingUser));
        when(trainerRepository.findByUserId(5L)).thenReturn(Optional.of(existingTrainer));
        when(userRepository.update(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(trainingTypeRepository.findByName(newTrainingTypeName)).thenReturn(Optional.empty());

        assertThrows(TrainingTypeNotFoundException.class,
                () -> service.update(username, "Firstname", "Lastname",
                        newTrainingTypeName, false));

        verify(userRepository).update(any(User.class));
        verify(trainerRepository, never()).update(any());
    }

    @Test
    void select_returnsTrainer_whenUserAndTrainerExist() {
        String username = "Alex.Ronaldo";
        User user = user(3L, username, true, "Alex", "Ronaldo");
        Trainer trainer = trainer(30L, 3L, 7L);

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(trainerRepository.findByUserId(3L)).thenReturn(Optional.of(trainer));

        Trainer result = service.select(username);
        assertSame(trainer, result);
    }

    @Test
    void select_throwsUserNotFound_whenUserMissing() {
        when(userRepository.findByUsername("NoName")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> service.select("NoName"));
        verify(trainerRepository, never()).findByUserId(anyLong());
    }

    @Test
    void select_throwsTrainerNotFound_whenTrainerMissing() {
        String username = "Alex.Ronaldo";
        User user = user(9L, username, true, "Alex", "Ronaldo");
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(trainerRepository.findByUserId(9L)).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class, () -> service.select(username));
    }
}
