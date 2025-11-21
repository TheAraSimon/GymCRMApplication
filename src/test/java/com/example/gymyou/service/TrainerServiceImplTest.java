package com.example.gymyou.service;

import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.service.impl.TrainerServiceImpl;
import com.example.gymyou.util.UsernamePasswordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TrainerServiceImplTest {
    private TrainerRepository trainerRepository;
    private UsernamePasswordService usernamePasswordService;
    private TrainerServiceImpl service;

    @BeforeEach
    void setUp() {
        trainerRepository = mock(TrainerRepository.class);
        usernamePasswordService = mock(UsernamePasswordService.class);
        service = new TrainerServiceImpl(trainerRepository, usernamePasswordService
        );
    }

    private Trainer trainer(Long id,
                            String username,
                            String firstName,
                            String lastName,
                            boolean active,
                            TrainingTypeName specialization,
                            String password) {
        Trainer trainer = new Trainer();
        trainer.setId(id);
        trainer.setUsername(username);
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setActive(active);
        trainer.setSpecialization(specialization);
        trainer.setPassword(password);
        return trainer;
    }

    @Test
    void givenValidInput_whenCreate_thenTrainerSavedAndReturned() {
        String firstName = "Alex";
        String lastName = "Ronaldo";
        TrainingTypeName specialization = TrainingTypeName.RESISTANCE;

        when(usernamePasswordService.generateUsername(firstName, lastName)).thenReturn("Alex.Ronaldo");
        when(usernamePasswordService.generatePassword()).thenReturn("pwd1234567");

        when(trainerRepository.save(any(Trainer.class))).thenAnswer(invocation -> {
            Trainer trainer = invocation.getArgument(0);
            trainer.setId(300L);
            return trainer;
        });

        Trainer result = service.create(firstName, lastName, specialization);

        verify(usernamePasswordService).generateUsername(firstName, lastName);
        verify(usernamePasswordService).generatePassword();

        verify(trainerRepository).save(argThat(trainer -> {
            assertEquals(firstName, trainer.getFirstName());
            assertEquals(lastName, trainer.getLastName());
            assertEquals("Alex.Ronaldo", trainer.getUsername());
            assertEquals("pwd1234567", trainer.getPassword());
            assertTrue(trainer.isActive());
            assertEquals(specialization, trainer.getSpecialization());
            return true;
        }));

        assertNotNull(result);
        assertEquals(300L, result.getId());
        assertEquals("Alex.Ronaldo", result.getUsername());
        assertEquals(TrainingTypeName.RESISTANCE, result.getSpecialization());
        assertTrue(result.isActive());
    }

    @Test
    void givenExistingTrainer_whenUpdate_thenOnlyAllowedFieldsUpdated() {
        String username = "Alex.Ronaldo";
        TrainingTypeName newSpecialization = TrainingTypeName.FITNESS;
        boolean newActive = false;

        Trainer existingTrainer = trainer(10L, username, "Alex", "Ronaldo", true, TrainingTypeName.STRETCHING, "pwdOld");

        when(trainerRepository.findByUsername(username)).thenReturn(Optional.of(existingTrainer));
        when(trainerRepository.update(any(Trainer.class))).thenAnswer(inv -> inv.getArgument(0));

        Trainer result = service.update(username, "IGNORED_FN", "IGNORED_LN", newSpecialization, newActive);

        verify(trainerRepository).update(argThat(t -> {
            assertEquals(10L, t.getId());
            assertEquals(username, t.getUsername());
            assertEquals("Alex", t.getFirstName());
            assertEquals("Ronaldo", t.getLastName());
            assertEquals("pwdOld", t.getPassword());
            assertFalse(t.isActive());
            assertEquals(newSpecialization, t.getSpecialization());
            return true;
        }));

        assertNotNull(result);
        assertEquals(10L, result.getId());
        assertFalse(result.isActive());
        assertEquals(newSpecialization, result.getSpecialization());
    }

    @Test
    void givenMissingTrainer_whenUpdate_thenThrowNotFound() {
        when(trainerRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> service.update("missing", "fn", "ln", TrainingTypeName.YOGA, true));

        verify(trainerRepository, never()).update(any());
    }

    @Test
    void givenExistingTrainer_whenSelectByUsername_thenReturnTrainer() {
        Trainer trainer = trainer(30L, "user3", "X", "Y", true, TrainingTypeName.FITNESS, "pwd");
        when(trainerRepository.findByUsername("user3")).thenReturn(Optional.of(trainer));

        Trainer result = service.selectTrainerByUsername("user3");
        assertSame(trainer, result);
    }

    @Test
    void givenMissingTrainer_whenSelectByUsername_thenThrowNotFound() {
        when(trainerRepository.findByUsername("nope")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class, () -> service.selectTrainerByUsername("nope"));
    }
}
