package com.example.gymyou.repository;

import com.example.gymyou.model.Trainer;
import com.example.gymyou.repository.impl.InMemoryTrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTrainerRepositoryTest {
    private InMemoryTrainerRepository inMemoryTrainerRepository;
    private Map<Long, Trainer> storage;

    @BeforeEach
    void setUp() {
        inMemoryTrainerRepository = new InMemoryTrainerRepository();
        storage = new ConcurrentHashMap<>();
        inMemoryTrainerRepository.setStorage(storage);
    }

    private Trainer trainer(Long id, Long userId, Long specializationTypeId) {
        Trainer trainer = new Trainer();
        trainer.setId(id);
        trainer.setUserId(userId);
        trainer.setSpecializationTypeId(specializationTypeId);
        return trainer;
    }

    @Test
    void save_assignsId_whenNull_andStoresEntity() {
        Trainer trainer = trainer(null, 100L, 1000L);

        Trainer savedTrainer = inMemoryTrainerRepository.save(trainer);

        assertNotNull(savedTrainer.getId(), "id must be assigned");
        assertEquals(100L, savedTrainer.getUserId());
        assertEquals(1000L, savedTrainer.getSpecializationTypeId());
        assertSame(savedTrainer, storage.get(savedTrainer.getId()), "object should be stored in storage map");
    }

    @Test
    void save_preservesId_whenProvided_andOverwrites() {
        Trainer existing = trainer(5L, 111L, 1001L);
        storage.put(5L, existing);
        Trainer updated = trainer(5L, 222L, 2002L);

        Trainer result = inMemoryTrainerRepository.save(updated);

        assertEquals(5L, result.getId());
        assertEquals(222L, result.getUserId());
        assertEquals(2002L, result.getSpecializationTypeId());
        assertSame(updated, storage.get(5L));
    }

    @Test
    void setStorage_setsSequenceToMaxExistingId() {
        Map<Long, Trainer> preStorage = new ConcurrentHashMap<>();
        preStorage.put(5L, trainer(5L, 500L, 5000L));
        preStorage.put(20L, trainer(20L, 600L, 6000L));

        inMemoryTrainerRepository.setStorage(preStorage);

        Trainer newTrainer = trainer(null, 700L, 7000L);
        Trainer saved = inMemoryTrainerRepository.save(newTrainer);

        assertEquals(21L, saved.getId());
        assertSame(saved, preStorage.get(21L));
    }

    @Test
    void findById_returnsPresentWhenExists_andEmptyOtherwise() {
        storage.put(1L, trainer(1L, 10L, 100L));

        assertTrue(inMemoryTrainerRepository.findById(1L).isPresent());
        assertTrue(inMemoryTrainerRepository.findById(2L).isEmpty());
    }

    @Test
    void findAll_returnsSnapshot_copyNotBacked() {
        storage.put(1L, trainer(1L, 10L, 100L));
        storage.put(2L, trainer(2L, 20L, 200L));

        List<Trainer> trainerList = inMemoryTrainerRepository.findAll();
        assertEquals(2, trainerList.size());

        trainerList.clear();
        assertEquals(2, inMemoryTrainerRepository.findAll().size());
        assertEquals(2, storage.size());
    }

    @Test
    void findByUserId_findsCorrect_orEmpty() {
        storage.put(1L, trainer(1L, 10L, 100L));
        storage.put(2L, trainer(2L, 20L, 200L));

        assertTrue(inMemoryTrainerRepository.findByUserId(20L).isPresent());
        assertEquals(2L, inMemoryTrainerRepository.findByUserId(20L).get().getId());

        assertTrue(inMemoryTrainerRepository.findByUserId(30L).isEmpty());
    }

    @Test
    void deleteById_removesExisting_andNoOperationIfMissing() {
        storage.put(1L, trainer(1L, 10L, 100L));
        storage.put(2L, trainer(2L, 20L, 200L));

        inMemoryTrainerRepository.deleteById(1L);
        assertEquals(1, storage.size());
        assertFalse(storage.containsKey(1L));
        assertTrue(storage.containsKey(2L));

        inMemoryTrainerRepository.deleteById(42L);
        assertEquals(1, storage.size());
        assertTrue(storage.containsKey(2L));
    }

    @Test
    void save_generatesIncreasingIdsFromEmpty() {
        Trainer a = inMemoryTrainerRepository.save(trainer(null, 1L, 11L));
        Trainer b = inMemoryTrainerRepository.save(trainer(null, 2L, 22L));
        Trainer c = inMemoryTrainerRepository.save(trainer(null, 3L, 33L));

        assertEquals(1L, a.getId());
        assertEquals(2L, b.getId());
        assertEquals(3L, c.getId());

        assertSame(a, storage.get(1L));
        assertSame(b, storage.get(2L));
        assertSame(c, storage.get(3L));
    }

    @Test
    void update_updatesOnlyMutableFields_whenExists() {
        Trainer existingTrainer = trainer(10L, 999L, 100L);
        storage.put(10L, existingTrainer);

        Trainer incomingTrainer = trainer(10L, 111L, 7777L);

        Trainer updatedTrainer = inMemoryTrainerRepository.update(incomingTrainer);

        assertNotNull(updatedTrainer);
        assertEquals(10L, updatedTrainer.getId(), "id must stay the same");
        assertEquals(999L, updatedTrainer.getUserId(), "userId must NOT change in update");
        assertEquals(7777L, updatedTrainer.getSpecializationTypeId(), "specializationTypeId should update");
        assertSame(updatedTrainer, storage.get(10L), "updated object should be the one stored");
    }

    @Test
    void update_returnsNull_whenNotExists() {
        Trainer incoming = trainer(777L, 1L, 123L);

        Trainer result = inMemoryTrainerRepository.update(incoming);

        assertNull(result);
        assertTrue(storage.isEmpty());
    }
}
