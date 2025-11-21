package com.example.gymyou.repository;

import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.impl.InMemoryTrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryTrainerRepositoryTest {
    private InMemoryTrainerRepository inMemoryTrainerRepository;
    private Map<Long, Trainer> storage;

    @BeforeEach
    void setUp() {
        storage = new ConcurrentHashMap<>();
        inMemoryTrainerRepository = new InMemoryTrainerRepository(storage);
    }

    private Trainer trainer(Long id,
                            String username,
                            String firstName,
                            String lastName,
                            boolean active,
                            TrainingTypeName specialization) {
        Trainer trainer = new Trainer();
        trainer.setId(id);
        trainer.setUsername(username);
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setActive(active);
        trainer.setSpecialization(specialization);
        return trainer;
    }

    @Test
    void givenTrainerWithoutId_whenSaved_thenIdAssignedAndStored() {
        Trainer trainer = trainer(null, "alex.r", "Alex", "Ronaldo", true, TrainingTypeName.FITNESS);

        Trainer saved = inMemoryTrainerRepository.save(trainer);

        assertNotNull(saved.getId(), "id must be assigned");
        assertEquals("alex.r", saved.getUsername());
        assertEquals("Alex", saved.getFirstName());
        assertEquals("Ronaldo", saved.getLastName());
        assertTrue(saved.isActive());
        assertEquals(TrainingTypeName.FITNESS, saved.getSpecialization());
        assertSame(saved, storage.get(saved.getId()), "object should be stored in storage map");
    }

    @Test
    void givenTrainerWithId_whenSaved_thenOverwrittenInStorage() {
        storage.put(5L, trainer(5L, "oldU", "Old", "Name", true, TrainingTypeName.YOGA));
        Trainer updatedTrainer = trainer(5L, "newU", "New", "Name", false, TrainingTypeName.STRETCHING);

        Trainer result = inMemoryTrainerRepository.save(updatedTrainer);

        assertEquals(5L, result.getId());
        assertEquals("newU", result.getUsername());
        assertEquals("New", result.getFirstName());
        assertEquals("Name", result.getLastName());
        assertFalse(result.isActive());
        assertEquals(TrainingTypeName.STRETCHING, result.getSpecialization());
        assertSame(updatedTrainer, storage.get(5L));
    }

    @Test
    void givenStorage_whenFindById_thenReturnsOptionalCorrectly() {
        storage.put(1L, trainer(1L, "u1", "A", "B", true, TrainingTypeName.FITNESS));

        assertTrue(inMemoryTrainerRepository.findById(1L).isPresent());
        assertTrue(inMemoryTrainerRepository.findById(2L).isEmpty());
    }

    @Test
    void givenStorage_whenFindAll_thenReturnsIndependentCopy() {
        storage.put(1L, trainer(1L, "u1", "A", "B", true, TrainingTypeName.FITNESS));
        storage.put(2L, trainer(2L, "u2", "C", "D", false, TrainingTypeName.YOGA));

        List<Trainer> trainerList = inMemoryTrainerRepository.findAll();
        assertEquals(2, trainerList.size());

        trainerList.clear();
        assertEquals(2, inMemoryTrainerRepository.findAll().size(), "should return snapshot, not backed by storage");
        assertEquals(2, storage.size());
    }

    @Test
    void givenStorage_whenDeleteById_thenRemovesExisting_orThrowsWhenMissing() {
        storage.put(1L, trainer(1L, "u1", "A", "B", true, TrainingTypeName.FITNESS));
        storage.put(2L, trainer(2L, "u2", "C", "D", false, TrainingTypeName.YOGA));

        inMemoryTrainerRepository.deleteById(1L);
        assertEquals(1, storage.size());
        assertFalse(storage.containsKey(1L));
        assertTrue(storage.containsKey(2L));

        assertThrows(TrainerNotFoundException.class, () -> inMemoryTrainerRepository.deleteById(42L));
        assertEquals(1, storage.size());
        assertTrue(storage.containsKey(2L));
    }

    @Test
    void givenEmptyStorage_whenMultipleSaves_thenIdsIncrementSequentially() {
        Trainer a = inMemoryTrainerRepository.save(trainer(null, "a", "A", "A", true, TrainingTypeName.FITNESS));
        Trainer b = inMemoryTrainerRepository.save(trainer(null, "b", "B", "B", true, TrainingTypeName.YOGA));
        Trainer c = inMemoryTrainerRepository.save(trainer(null, "c", "C", "C", true, TrainingTypeName.ZUMBA));

        assertEquals(1L, a.getId());
        assertEquals(2L, b.getId());
        assertEquals(3L, c.getId());

        assertSame(a, storage.get(1L));
        assertSame(b, storage.get(2L));
        assertSame(c, storage.get(3L));
    }

    @Test
    void givenExistingTrainer_whenUpdate_thenOnlyMutableFieldsChange() {
        Trainer existing = trainer(10L, "origU", "Alex", "Ronaldo", true, TrainingTypeName.FITNESS);
        storage.put(10L, existing);

        Trainer incomingTrainer = trainer(10L, "changedU", "ChangedFirst", "ChangedLast", false, TrainingTypeName.YOGA);

        Trainer updatedTrainer = inMemoryTrainerRepository.update(incomingTrainer);

        assertNotNull(updatedTrainer);
        assertEquals(10L, updatedTrainer.getId());
        assertEquals("origU", updatedTrainer.getUsername());
        assertEquals("Alex", updatedTrainer.getFirstName());
        assertEquals("Ronaldo", updatedTrainer.getLastName());
        assertFalse(updatedTrainer.isActive());
        assertEquals(TrainingTypeName.YOGA, updatedTrainer.getSpecialization());
        assertSame(updatedTrainer, storage.get(10L));
    }

    @Test
    void givenMissingTrainer_whenUpdate_thenThrowsNotFound() {
        Trainer incomingTrainer = trainer(777L, "ghost", "X", "Y", true, TrainingTypeName.RESISTANCE);

        assertThrows(TrainerNotFoundException.class, () -> inMemoryTrainerRepository.update(incomingTrainer));
        assertTrue(storage.isEmpty());
    }

    @Test
    void givenStorage_whenFindByUsername_thenReturnsExpectedResult() {
        storage.put(1L, trainer(1L, "user.one", "A", "B", true, TrainingTypeName.FITNESS));
        storage.put(2L, trainer(2L, "user.two", "C", "D", false, TrainingTypeName.YOGA));

        assertTrue(inMemoryTrainerRepository.findByUsername("user.two").isPresent());
        assertEquals(2L, inMemoryTrainerRepository.findByUsername("user.two").get().getId());

        assertTrue(inMemoryTrainerRepository.findByUsername("missing").isEmpty());
    }

    @Test
    void givenStorage_whenFindByFirstNameAndLastName_thenMatchesCaseInsensitive_andFiltersInvalidArgs() {
        storage.put(1L, trainer(1L, "u1", "Peter", "Parker", true, TrainingTypeName.FITNESS));
        storage.put(2L, trainer(2L, "u2", "peter", "parker", false, TrainingTypeName.YOGA));
        storage.put(3L, trainer(3L, "u3", "Miles", "Morales", true, TrainingTypeName.ZUMBA));

        List<Trainer> trainerList = inMemoryTrainerRepository.findByFirstNameAndLastName("  PETER ", " parker ");
        assertEquals(2, trainerList.size());
        assertTrue(trainerList.stream()
                .allMatch(trainer ->
                        trainer.getFirstName().equalsIgnoreCase("peter") &&
                        trainer.getLastName().equalsIgnoreCase("parker")));

        assertTrue(inMemoryTrainerRepository.findByFirstNameAndLastName(null, "Parker").isEmpty());
        assertTrue(inMemoryTrainerRepository.findByFirstNameAndLastName("Peter", null).isEmpty());
        assertTrue(inMemoryTrainerRepository.findByFirstNameAndLastName("  ", "Parker").isEmpty());
        assertTrue(inMemoryTrainerRepository.findByFirstNameAndLastName("Peter", "   ").isEmpty());
    }
}
