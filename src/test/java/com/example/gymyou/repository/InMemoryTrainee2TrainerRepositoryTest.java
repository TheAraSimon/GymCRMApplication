package com.example.gymyou.repository;

import com.example.gymyou.model.Trainee2Trainer;
import com.example.gymyou.repository.impl.InMemoryTrainee2TrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import java.util.concurrent.*;

public class InMemoryTrainee2TrainerRepositoryTest {
    private InMemoryTrainee2TrainerRepository inMemoryTrainee2TrainerRepositoryTest;
    private Map<Long, Trainee2Trainer> storage;

    @BeforeEach
    void setUp() {
        inMemoryTrainee2TrainerRepositoryTest = new InMemoryTrainee2TrainerRepository();
        storage = new ConcurrentHashMap<>();
        inMemoryTrainee2TrainerRepositoryTest.setStorage(storage);
    }

    private Trainee2Trainer trainee2Trainer(Long id, Long traineeId, Long trainerId) {
        Trainee2Trainer trainee2Trainer = new Trainee2Trainer();
        trainee2Trainer.setId(id);
        trainee2Trainer.setTraineeId(traineeId);
        trainee2Trainer.setTrainerId(trainerId);
        return trainee2Trainer;
    }

    @Test
    void save_assignsId_whenNull_andStoresEntity() {
        Trainee2Trainer t = trainee2Trainer(null, 10L, 100L);

        Trainee2Trainer saved = inMemoryTrainee2TrainerRepositoryTest.save(t);

        assertNotNull(saved.getId(), "id must be assigned");
        assertEquals(10L, saved.getTraineeId());
        assertEquals(100L, saved.getTrainerId());
        assertSame(saved, storage.get(saved.getId()), "object should be stored in storage map");
    }

    @Test
    void save_preservesId_whenProvided_andOverwrites() {
        Trainee2Trainer existing = trainee2Trainer(5L, 1L, 11L);
        storage.put(5L, existing);
        Trainee2Trainer updated = trainee2Trainer(5L, 2L, 22L);

        Trainee2Trainer result = inMemoryTrainee2TrainerRepositoryTest.save(updated);

        assertEquals(5L, result.getId());
        assertEquals(2L, result.getTraineeId());
        assertEquals(22L, result.getTrainerId());
        assertSame(updated, storage.get(5L));
    }

    @Test
    void setStorage_setsSequenceToMaxExistingId() {
        Map<Long, Trainee2Trainer> preStorage = new ConcurrentHashMap<>();
        preStorage.put(5L, trainee2Trainer(5L, 50L, 500L));
        preStorage.put(20L, trainee2Trainer(20L, 60L, 600L));

        inMemoryTrainee2TrainerRepositoryTest.setStorage(preStorage);

        Trainee2Trainer newTrainee2Trainer = trainee2Trainer(null, 70L, 700L);
        Trainee2Trainer savedTrainee2Trainer = inMemoryTrainee2TrainerRepositoryTest.save(newTrainee2Trainer);

        assertEquals(21L, savedTrainee2Trainer.getId());
        assertSame(savedTrainee2Trainer, preStorage.get(21L));
    }

    @Test
    void findById_returnsPresentWhenExists_andEmptyOtherwise() {
        storage.put(1L, trainee2Trainer(1L, 10L, 100L));

        assertTrue(inMemoryTrainee2TrainerRepositoryTest.findById(1L).isPresent());
        assertTrue(inMemoryTrainee2TrainerRepositoryTest.findById(2L).isEmpty());
    }

    @Test
    void findAll_returnsSnapshot_copyNotBacked() {
        storage.put(1L, trainee2Trainer(1L, 10L, 100L));
        storage.put(2L, trainee2Trainer(2L, 20L, 200L));

        List<Trainee2Trainer> trainee2TrainerList = inMemoryTrainee2TrainerRepositoryTest.findAll();
        assertEquals(2, trainee2TrainerList.size());

        trainee2TrainerList.clear();
        assertEquals(2, inMemoryTrainee2TrainerRepositoryTest.findAll().size());
        assertEquals(2, storage.size());
    }

    @Test
    void findAllByTraineeId_filtersProperly() {
        storage.put(1L, trainee2Trainer(1L, 10L, 100L));
        storage.put(2L, trainee2Trainer(2L, 10L, 200L));
        storage.put(3L, trainee2Trainer(3L, 20L, 200L));

        List<Trainee2Trainer> traineesWithId10 = inMemoryTrainee2TrainerRepositoryTest.findAllByTraineeId(10L);
        assertEquals(2, traineesWithId10.size());
        assertTrue(traineesWithId10.stream().allMatch(trainee2Trainer -> trainee2Trainer.getTraineeId().equals(10L)));

        List<Trainee2Trainer> traineesWithId30 = inMemoryTrainee2TrainerRepositoryTest.findAllByTraineeId(30L);
        assertTrue(traineesWithId30.isEmpty());
    }

    @Test
    void findAllByTrainerId_filtersProperly() {
        storage.put(1L, trainee2Trainer(1L, 10L, 100L));
        storage.put(2L, trainee2Trainer(2L, 10L, 200L));
        storage.put(3L, trainee2Trainer(3L, 20L, 200L));

        List<Trainee2Trainer> trainersWithId200 = inMemoryTrainee2TrainerRepositoryTest.findAllByTrainerId(200L);
        assertEquals(2, trainersWithId200.size());
        assertTrue(trainersWithId200.stream().allMatch(trainee2Trainer -> trainee2Trainer.getTrainerId().equals(200L)));

        List<Trainee2Trainer> trainersWithId300 = inMemoryTrainee2TrainerRepositoryTest.findAllByTrainerId(300L);
        assertTrue(trainersWithId300.isEmpty());
    }

    @Test
    void deleteByTraineeIdAndTrainerId_deletesExactlyOneMatch_ifPresent() {
        storage.put(1L, trainee2Trainer(1L, 10L, 100L));
        storage.put(2L, trainee2Trainer(2L, 10L, 200L));
        storage.put(3L, trainee2Trainer(3L, 20L, 200L));

        inMemoryTrainee2TrainerRepositoryTest.deleteByTraineeIdAndTrainerId(10L, 200L);

        assertEquals(2, storage.size());
        assertFalse(storage.containsKey(2L));
        assertTrue(storage.containsKey(1L));
        assertTrue(storage.containsKey(3L));
    }

    @Test
    void deleteByTraineeIdAndTrainerId_noOperation_whenNoMatch() {
        storage.put(1L, trainee2Trainer(1L, 10L, 100L));

        inMemoryTrainee2TrainerRepositoryTest.deleteByTraineeIdAndTrainerId(99L, 999L);

        assertEquals(1, storage.size());
        assertTrue(storage.containsKey(1L));
    }

    @Test
    void deleteById_removesExisting_andNoOperationIfMissing() {
        storage.put(1L, trainee2Trainer(1L, 10L, 100L));
        storage.put(2L, trainee2Trainer(2L, 20L, 200L));

        inMemoryTrainee2TrainerRepositoryTest.deleteById(1L);
        assertEquals(1, storage.size());
        assertFalse(storage.containsKey(1L));
        assertTrue(storage.containsKey(2L));

        inMemoryTrainee2TrainerRepositoryTest.deleteById(42L);
        assertEquals(1, storage.size());
        assertTrue(storage.containsKey(2L));
    }

    @Test
    void save_generatesIncreasingIdsFromEmpty() {
        Trainee2Trainer a = inMemoryTrainee2TrainerRepositoryTest.save(trainee2Trainer(null, 1L, 11L));
        Trainee2Trainer b = inMemoryTrainee2TrainerRepositoryTest.save(trainee2Trainer(null, 2L, 22L));
        Trainee2Trainer c = inMemoryTrainee2TrainerRepositoryTest.save(trainee2Trainer(null, 3L, 33L));

        assertEquals(1L, a.getId());
        assertEquals(2L, b.getId());
        assertEquals(3L, c.getId());

        assertSame(a, storage.get(1L));
        assertSame(b, storage.get(2L));
        assertSame(c, storage.get(3L));
    }
}
