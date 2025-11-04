package com.example.gymyou.repository;

import com.example.gymyou.model.TrainingType;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.impl.InMemoryTrainingTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTrainingTypeRepositoryTest {
    private InMemoryTrainingTypeRepository inMemoryTrainingTypeRepository;
    private Map<Long, TrainingType> storage;

    @BeforeEach
    void setUp() {
        inMemoryTrainingTypeRepository = new InMemoryTrainingTypeRepository();
        storage = new ConcurrentHashMap<>();
        inMemoryTrainingTypeRepository.setStorage(storage);
    }

    private TrainingType trainingType(Long id, TrainingTypeName name) {
        TrainingType trainingType = new TrainingType();
        trainingType.setId(id);
        trainingType.setTrainingTypeName(name);
        return trainingType;
    }

    @Test
    void save_assignsId_whenNull_andStoresEntity() {
        TrainingType trainingType = trainingType(null, TrainingTypeName.FITNESS);

        TrainingType savedTrainingType = inMemoryTrainingTypeRepository.save(trainingType);

        assertNotNull(savedTrainingType.getId(), "id must be assigned");
        assertEquals(TrainingTypeName.FITNESS, savedTrainingType.getTrainingTypeName());
        assertSame(savedTrainingType, storage.get(savedTrainingType.getId()), "object should be stored in storage map");
    }

    @Test
    void save_preservesId_whenProvided_andOverwrites() {
        TrainingType existingTrainingType = trainingType(5L, TrainingTypeName.FITNESS);
        storage.put(5L, existingTrainingType);
        TrainingType updatedTrainingType = trainingType(5L, TrainingTypeName.YOGA);

        TrainingType result = inMemoryTrainingTypeRepository.save(updatedTrainingType);

        assertEquals(5L, result.getId());
        assertEquals(TrainingTypeName.YOGA, result.getTrainingTypeName());
        assertSame(updatedTrainingType, storage.get(5L));
    }

    @Test
    void setStorage_setsSequenceToMaxExistingId() {
        Map<Long, TrainingType> preStorage = new ConcurrentHashMap<>();
        preStorage.put(5L, trainingType(5L, TrainingTypeName.FITNESS));
        preStorage.put(20L, trainingType(20L, TrainingTypeName.YOGA));

        inMemoryTrainingTypeRepository.setStorage(preStorage);

        TrainingType newTrainingType = trainingType(null, TrainingTypeName.ZUMBA);
        TrainingType savedTrainingType = inMemoryTrainingTypeRepository.save(newTrainingType);

        assertEquals(21L, savedTrainingType.getId());
        assertSame(savedTrainingType, preStorage.get(21L));
    }

    @Test
    void findById_returnsPresentWhenExists_andEmptyOtherwise() {
        storage.put(1L, trainingType(1L, TrainingTypeName.FITNESS));

        assertTrue(inMemoryTrainingTypeRepository.findById(1L).isPresent());
        assertTrue(inMemoryTrainingTypeRepository.findById(2L).isEmpty());
    }

    @Test
    void findByName_returnsPresentWhenExists_andEmptyOtherwise() {
        storage.put(1L, trainingType(1L, TrainingTypeName.FITNESS));
        storage.put(2L, trainingType(2L, TrainingTypeName.YOGA));

        assertTrue(inMemoryTrainingTypeRepository.findByName(TrainingTypeName.YOGA).isPresent());
        assertTrue(inMemoryTrainingTypeRepository.findByName(TrainingTypeName.ZUMBA).isEmpty());
    }

    @Test
    void findAll_returnsSnapshot_copyNotBacked() {
        storage.put(1L, trainingType(1L, TrainingTypeName.FITNESS));
        storage.put(2L, trainingType(2L, TrainingTypeName.YOGA));

        List<TrainingType> list = inMemoryTrainingTypeRepository.findAll();
        assertEquals(2, list.size());

        list.clear();
        assertEquals(2, inMemoryTrainingTypeRepository.findAll().size(), "should be a snapshot, not backed by storage");
        assertEquals(2, storage.size());
    }

    @Test
    void deleteById_removesExisting_andNoOperationIfMissing() {
        storage.put(1L, trainingType(1L, TrainingTypeName.FITNESS));
        storage.put(2L, trainingType(2L, TrainingTypeName.YOGA));

        inMemoryTrainingTypeRepository.deleteById(1L);
        assertEquals(1, storage.size());
        assertFalse(storage.containsKey(1L));
        assertTrue(storage.containsKey(2L));

        inMemoryTrainingTypeRepository.deleteById(42L);
        assertEquals(1, storage.size());
        assertTrue(storage.containsKey(2L));
    }

    @Test
    void save_generatesIncreasingIdsFromEmpty() {
        TrainingType a = inMemoryTrainingTypeRepository.save(trainingType(null, TrainingTypeName.FITNESS));
        TrainingType b = inMemoryTrainingTypeRepository.save(trainingType(null, TrainingTypeName.YOGA));
        TrainingType c = inMemoryTrainingTypeRepository.save(trainingType(null, TrainingTypeName.ZUMBA));

        assertEquals(1L, a.getId());
        assertEquals(2L, b.getId());
        assertEquals(3L, c.getId());

        assertSame(a, storage.get(1L));
        assertSame(b, storage.get(2L));
        assertSame(c, storage.get(3L));
    }
}
