package com.example.gymyou.repository;

import com.example.gymyou.exception.TrainingNotFoundException;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.impl.InMemoryTrainingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryTrainingRepositoryTest {
    private InMemoryTrainingRepository inMemoryTrainingRepository;
    private Map<Long, Training> storage;

    @BeforeEach
    void setUp() {
        storage = new ConcurrentHashMap<>();
        inMemoryTrainingRepository = new InMemoryTrainingRepository(storage);
    }

    private Training training(
            Long id,
            Long traineeId,
            Long trainerId,
            String name,
            LocalDate date,
            TrainingTypeName type,
            Integer duration) {
        Training training = new Training();
        training.setId(id);
        training.setTraineeId(traineeId);
        training.setTrainerId(trainerId);
        training.setTrainingName(name);
        training.setTrainingDate(date);
        training.setTrainingType(type);
        training.setTrainingDurationMinutes(duration);
        return training;
    }

    @Test
    void givenTrainingWithoutId_whenSaved_thenIdAssignedAndStored() {
        Training training = training(null, 10L, 100L, "Cardio",
                LocalDate.of(2025, 1, 2), TrainingTypeName.FITNESS, 60);

        Training savedTraining = inMemoryTrainingRepository.save(training);

        assertNotNull(savedTraining.getId(), "id must be assigned");
        assertEquals(10L, savedTraining.getTraineeId());
        assertEquals(100L, savedTraining.getTrainerId());
        assertEquals("Cardio", savedTraining.getTrainingName());
        assertEquals(LocalDate.of(2025, 1, 2), savedTraining.getTrainingDate());
        assertEquals(TrainingTypeName.FITNESS, savedTraining.getTrainingType());
        assertEquals(60, savedTraining.getTrainingDurationMinutes());
        assertSame(savedTraining, storage.get(savedTraining.getId()), "object should be stored");
    }

    @Test
    void givenTrainingWithId_whenSaved_thenOverwrittenInStorage() {
        storage.put(5L, training(5L, 1L, 11L, "Old",
                LocalDate.of(2024, 1, 1), TrainingTypeName.YOGA, 30));
        Training updated = training(5L, 2L, 22L, "New",
                LocalDate.of(2026, 6, 6), TrainingTypeName.RESISTANCE, 55);

        Training result = inMemoryTrainingRepository.save(updated);

        assertEquals(5L, result.getId());
        assertEquals(2L, result.getTraineeId());
        assertEquals(22L, result.getTrainerId());
        assertEquals("New", result.getTrainingName());
        assertEquals(LocalDate.of(2026, 6, 6), result.getTrainingDate());
        assertEquals(TrainingTypeName.RESISTANCE, result.getTrainingType());
        assertEquals(55, result.getTrainingDurationMinutes());
        assertSame(updated, storage.get(5L));
    }

    @Test
    void givenStorage_whenSetStorage_thenSequenceResetsToMax() {
        Map<Long, Training> newStorage = new ConcurrentHashMap<>();
        newStorage.put(7L, training(7L, 1L, 1L, "X",
                LocalDate.of(2024, 4, 4), TrainingTypeName.STRETCHING, 20));
        newStorage.put(12L, training(12L, 2L, 2L, "Y",
                LocalDate.of(2024, 5, 5), TrainingTypeName.FITNESS, 25));

        inMemoryTrainingRepository.setStorage(newStorage);

        Training savedTraining = inMemoryTrainingRepository.save(training(null, 3L, 3L, "Z",
                LocalDate.of(2024, 6, 6), TrainingTypeName.RESISTANCE, 35));

        assertEquals(13L, savedTraining.getId());
        assertSame(savedTraining, newStorage.get(13L));
    }

    @Test
    void givenStorage_whenFindById_thenReturnsOptionalCorrectly() {
        storage.put(1L, training(1L, 1L, 11L, "A",
                LocalDate.of(2025, 1, 1), TrainingTypeName.FITNESS, 30));

        assertTrue(inMemoryTrainingRepository.findById(1L).isPresent());
        assertTrue(inMemoryTrainingRepository.findById(2L).isEmpty());
    }

    @Test
    void givenStorage_whenFindAll_thenReturnsIndependentSnapshot() {
        storage.put(1L, training(1L, 1L, 11L, "A",
                LocalDate.of(2025, 1, 1), TrainingTypeName.FITNESS, 30));
        storage.put(2L, training(2L, 2L, 22L, "B",
                LocalDate.of(2025, 2, 2), TrainingTypeName.YOGA, 40));

        List<Training> trainingList = inMemoryTrainingRepository.findAll();
        assertEquals(2, trainingList.size());

        trainingList.clear();
        assertEquals(2, inMemoryTrainingRepository.findAll().size(), "should be a snapshot");
        assertEquals(2, storage.size());
    }

    @Test
    void givenExistingTraining_whenUpdate_thenAllMutableFieldsChange() {
        Training existingTraining = training(10L, 1L, 11L, "Old",
                LocalDate.of(2025, 1, 1), TrainingTypeName.YOGA, 30);
        storage.put(10L, existingTraining);

        Training incomingTraining = training(10L, 2L, 22L, "New",
                LocalDate.of(2026, 6, 6), TrainingTypeName.RESISTANCE, 55);

        Training updatedTraining = inMemoryTrainingRepository.update(incomingTraining);

        assertNotNull(updatedTraining);
        assertEquals(10L, updatedTraining.getId());
        assertEquals(2L, updatedTraining.getTraineeId());
        assertEquals(22L, updatedTraining.getTrainerId());
        assertEquals("New", updatedTraining.getTrainingName());
        assertEquals(LocalDate.of(2026, 6, 6), updatedTraining.getTrainingDate());
        assertEquals(TrainingTypeName.RESISTANCE, updatedTraining.getTrainingType());
        assertEquals(55, updatedTraining.getTrainingDurationMinutes());
        assertSame(updatedTraining, storage.get(10L));
    }

    @Test
    void givenMissingTraining_whenUpdate_thenThrowsNotFound() {
        Training incomingTraining = training(777L, 1L, 11L, "Ghost",
                LocalDate.of(2025, 1, 1), TrainingTypeName.FITNESS, 30);

        assertThrows(TrainingNotFoundException.class, () -> inMemoryTrainingRepository.update(incomingTraining));
        assertTrue(storage.isEmpty());
    }

    @Test
    void givenStorage_whenDeleteById_thenRemovesExisting_orThrowsWhenMissing() {
        storage.put(1L, training(1L, 1L, 11L, "A",
                LocalDate.of(2025, 1, 1), TrainingTypeName.FITNESS, 30));
        storage.put(2L, training(2L, 2L, 22L, "B",
                LocalDate.of(2025, 2, 2), TrainingTypeName.YOGA, 40));

        inMemoryTrainingRepository.deleteById(1L);
        assertEquals(1, storage.size());
        assertFalse(storage.containsKey(1L));
        assertTrue(storage.containsKey(2L));

        assertThrows(TrainingNotFoundException.class, () -> inMemoryTrainingRepository.deleteById(42L));
        assertEquals(1, storage.size());
        assertTrue(storage.containsKey(2L));
    }

    @Test
    void givenEmptyStorage_whenMultipleSaves_thenIdsIncrementSequentially() {
        Training a = inMemoryTrainingRepository.save(training(null, 1L, 11L, "A",
                LocalDate.of(2025, 1, 1), TrainingTypeName.FITNESS, 30));
        Training b = inMemoryTrainingRepository.save(training(null, 2L, 22L, "B",
                LocalDate.of(2025, 2, 2), TrainingTypeName.YOGA, 40));
        Training c = inMemoryTrainingRepository.save(training(null, 3L, 33L, "C",
                LocalDate.of(2025, 3, 3), TrainingTypeName.ZUMBA, 50));

        assertEquals(1L, a.getId());
        assertEquals(2L, b.getId());
        assertEquals(3L, c.getId());

        assertSame(a, storage.get(1L));
        assertSame(b, storage.get(2L));
        assertSame(c, storage.get(3L));
    }
}
