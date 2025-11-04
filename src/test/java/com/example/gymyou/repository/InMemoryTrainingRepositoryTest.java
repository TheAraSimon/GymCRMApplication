package com.example.gymyou.repository;

import com.example.gymyou.model.Training;
import com.example.gymyou.repository.impl.InMemoryTrainingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTrainingRepositoryTest {
    private InMemoryTrainingRepository inMemoryTrainingRepository;
    private Map<Long, Training> storage;

    @BeforeEach
    void setUp() {
        inMemoryTrainingRepository = new InMemoryTrainingRepository();
        storage = new ConcurrentHashMap<>();
        inMemoryTrainingRepository.setStorage(storage);
    }

    private Training training(
            Long id,
            Long traineeId,
            Long trainerId,
            Long trainingTypeId,
            LocalDate date,
            String name,
            Integer duration
    ) {
        Training training = new Training();
        training.setId(id);
        training.setTraineeId(traineeId);
        training.setTrainerId(trainerId);
        training.setTrainingTypeId(trainingTypeId);
        training.setTrainingDate(date);
        training.setTrainingName(name);
        training.setTrainingDurationMinutes(duration);
        return training;
    }

    @Test
    void save_assignsId_whenNull_andStoresEntity() {
        Training training = training(null, 1L, 11L, 111L, LocalDate.of(2025, 1, 2), "Cardio", 60);

        Training savedTraining = inMemoryTrainingRepository.save(training);

        assertNotNull(savedTraining.getId(), "id must be assigned");
        assertEquals(1L, savedTraining.getTraineeId());
        assertEquals(11L, savedTraining.getTrainerId());
        assertEquals(111L, savedTraining.getTrainingTypeId());
        assertEquals(LocalDate.of(2025, 1, 2), savedTraining.getTrainingDate());
        assertEquals("Cardio", savedTraining.getTrainingName());
        assertEquals(60, savedTraining.getTrainingDurationMinutes());
        assertSame(savedTraining, storage.get(savedTraining.getId()), "object should be stored in storage map");
    }

    @Test
    void save_preservesId_whenProvided_andOverwrites() {
        Training existingTraining = training(5L, 1L, 11L, 111L, LocalDate.of(2025, 1, 2), "Cardio", 60);
        storage.put(5L, existingTraining);
        Training updatedTraining = training(5L, 2L, 22L, 222L, LocalDate.of(2026, 2, 3), "Yoga", 45);

        Training resultTraining = inMemoryTrainingRepository.save(updatedTraining);

        assertEquals(5L, resultTraining.getId());
        assertEquals(2L, resultTraining.getTraineeId());
        assertEquals(22L, resultTraining.getTrainerId());
        assertEquals(222L, resultTraining.getTrainingTypeId());
        assertEquals(LocalDate.of(2026, 2, 3), resultTraining.getTrainingDate());
        assertEquals("Yoga", resultTraining.getTrainingName());
        assertEquals(45, resultTraining.getTrainingDurationMinutes());
        assertSame(updatedTraining, storage.get(5L));
    }

    @Test
    void setStorage_setsSequenceToMaxExistingId() {
        Map<Long, Training> preStorage = new ConcurrentHashMap<>();
        preStorage.put(5L, training(5L, 10L, 100L, 1000L, LocalDate.of(2025, 1, 1), "A", 30));
        preStorage.put(20L, training(20L, 20L, 200L, 2000L, LocalDate.of(2025, 2, 2), "B", 40));

        inMemoryTrainingRepository.setStorage(preStorage);

        Training newTraining = training(null, 30L, 300L, 3000L, LocalDate.of(2025, 3, 3), "C", 50);
        Training savedTraining = inMemoryTrainingRepository.save(newTraining);

        assertEquals(21L, savedTraining.getId());
        assertSame(savedTraining, preStorage.get(21L));
    }

    @Test
    void findById_returnsPresentWhenExists_andEmptyOtherwise() {
        storage.put(1L, training(1L, 1L, 11L, 111L, LocalDate.of(2025, 1, 1), "A", 30));

        assertTrue(inMemoryTrainingRepository.findById(1L).isPresent());
        assertTrue(inMemoryTrainingRepository.findById(2L).isEmpty());
    }

    @Test
    void findAll_returnsSnapshot_copyNotBacked() {
        storage.put(1L, training(1L, 1L, 11L, 111L, LocalDate.of(2025, 1, 1), "A", 30));
        storage.put(2L, training(2L, 2L, 22L, 222L, LocalDate.of(2025, 2, 2), "B", 40));

        List<Training> trainingList = inMemoryTrainingRepository.findAll();
        assertEquals(2, trainingList.size());

        trainingList.clear();
        assertEquals(2, inMemoryTrainingRepository.findAll().size(), "should be a snapshot, not backed by storage");
        assertEquals(2, storage.size());
    }

    @Test
    void update_updatesAllMutableFields_whenExists() {
        Training existingTraining = training(10L, 1L, 11L, 111L, LocalDate.of(2025, 1, 1), "Old", 30);
        storage.put(10L, existingTraining);

        Training incomingTraining = training(10L, 2L, 22L, 222L, LocalDate.of(2026, 6, 6), "New", 55);

        Training updatedTraining = inMemoryTrainingRepository.update(incomingTraining);

        assertNotNull(updatedTraining);
        assertEquals(10L, updatedTraining.getId());
        assertEquals(2L, updatedTraining.getTraineeId());
        assertEquals(22L, updatedTraining.getTrainerId());
        assertEquals(222L, updatedTraining.getTrainingTypeId());
        assertEquals(LocalDate.of(2026, 6, 6), updatedTraining.getTrainingDate());
        assertEquals("New", updatedTraining.getTrainingName());
        assertEquals(55, updatedTraining.getTrainingDurationMinutes());
        assertSame(updatedTraining, storage.get(10L));
    }

    @Test
    void update_returnsNull_whenNotExists() {
        Training incomingTraining = training(777L, 1L, 11L, 111L, LocalDate.of(2025, 1, 1), "X", 30);

        Training resultTraining = inMemoryTrainingRepository.update(incomingTraining);

        assertNull(resultTraining);
        assertTrue(storage.isEmpty());
    }

    @Test
    void deleteById_removesExisting_andNoOperationIfMissing() {
        storage.put(1L, training(1L, 1L, 11L, 111L, LocalDate.of(2025, 1, 1), "A", 30));
        storage.put(2L, training(2L, 2L, 22L, 222L, LocalDate.of(2025, 2, 2), "B", 40));

        inMemoryTrainingRepository.deleteById(1L);
        assertEquals(1, storage.size());
        assertFalse(storage.containsKey(1L));
        assertTrue(storage.containsKey(2L));

        inMemoryTrainingRepository.deleteById(42L);
        assertEquals(1, storage.size());
        assertTrue(storage.containsKey(2L));
    }

    @Test
    void save_generatesIncreasingIdsFromEmpty() {
        Training a = inMemoryTrainingRepository.save(training(null, 1L, 11L, 111L, LocalDate.of(2025, 1, 1), "A", 30));
        Training b = inMemoryTrainingRepository.save(training(null, 2L, 22L, 222L, LocalDate.of(2025, 2, 2), "B", 40));
        Training c = inMemoryTrainingRepository.save(training(null, 3L, 33L, 333L, LocalDate.of(2025, 3, 3), "C", 50));

        assertEquals(1L, a.getId());
        assertEquals(2L, b.getId());
        assertEquals(3L, c.getId());

        assertSame(a, storage.get(1L));
        assertSame(b, storage.get(2L));
        assertSame(c, storage.get(3L));
    }
}
