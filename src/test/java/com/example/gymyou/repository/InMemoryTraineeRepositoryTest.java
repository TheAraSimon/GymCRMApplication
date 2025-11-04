package com.example.gymyou.repository;

import com.example.gymyou.model.Trainee;
import com.example.gymyou.repository.impl.InMemoryTraineeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTraineeRepositoryTest {
    private InMemoryTraineeRepository inMemoryTraineeRepository;
    private Map<Long, Trainee> storage;

    @BeforeEach
    void setUp() {
        inMemoryTraineeRepository = new InMemoryTraineeRepository();
        storage = new ConcurrentHashMap<>();
        inMemoryTraineeRepository.setStorage(storage);
    }

    private Trainee trainee(Long id, Long userId, String address, LocalDate dateOfBirth) {
        Trainee trainee = new Trainee();
        trainee.setId(id);
        trainee.setUserId(userId);
        trainee.setAddress(address);
        trainee.setDateOfBirth(dateOfBirth);
        return trainee;
    }

    @Test
    void save_assignsId_whenNull_andStoresEntity() {
        Trainee trainee = trainee(null, 100L, "Addr 1", LocalDate.of(1990, 1, 1));

        Trainee saved = inMemoryTraineeRepository.save(trainee);

        assertNotNull(saved.getId(), "id must be assigned");
        assertEquals(100L, saved.getUserId());
        assertEquals("Addr 1", saved.getAddress());
        assertEquals(LocalDate.of(1990, 1, 1), saved.getDateOfBirth());
        assertSame(saved, storage.get(saved.getId()), "object should be stored in storage map");
    }

    @Test
    void save_preservesId_whenProvided_andOverwrites() {
        Trainee existingTrainee = trainee(5L, 111L, "Old Addr", LocalDate.of(1980, 1, 1));
        storage.put(5L, existingTrainee);
        Trainee updatedTrainee = trainee(5L, 222L, "New Addr", LocalDate.of(1985, 5, 5));

        Trainee result = inMemoryTraineeRepository.save(updatedTrainee);

        assertEquals(5L, result.getId());
        assertEquals(222L, result.getUserId());
        assertEquals("New Addr", result.getAddress());
        assertEquals(LocalDate.of(1985, 5, 5), result.getDateOfBirth());
        assertSame(updatedTrainee, storage.get(5L));
    }

    @Test
    void setStorage_setsSequenceToMaxExistingId() {
        Map<Long, Trainee> preStorage = new ConcurrentHashMap<>();
        preStorage.put(5L, trainee(5L, 500L, "A", LocalDate.of(1999, 1, 1)));
        preStorage.put(20L, trainee(20L, 600L, "B", LocalDate.of(1998, 2, 2)));

        inMemoryTraineeRepository.setStorage(preStorage);

        Trainee newTrainee = trainee(null, 700L, "C", LocalDate.of(1997, 3, 3));
        Trainee savedTrainee = inMemoryTraineeRepository.save(newTrainee);

        assertEquals(21L, savedTrainee.getId());
        assertSame(savedTrainee, preStorage.get(21L));
    }

    @Test
    void findById_returnsPresentWhenExists_andEmptyOtherwise() {
        storage.put(1L, trainee(1L, 100L, "X", LocalDate.of(1990, 1, 1)));

        assertTrue(inMemoryTraineeRepository.findById(1L).isPresent());
        assertTrue(inMemoryTraineeRepository.findById(2L).isEmpty());
    }

    @Test
    void findAll_returnsSnapshot_copyNotBacked() {
        storage.put(1L, trainee(1L, 100L, "X", LocalDate.of(1990, 1, 1)));
        storage.put(2L, trainee(2L, 200L, "Y", LocalDate.of(1991, 2, 2)));

        List<Trainee> traineeList = inMemoryTraineeRepository.findAll();
        assertEquals(2, traineeList.size());

        traineeList.clear();
        assertEquals(2, inMemoryTraineeRepository.findAll().size());
        assertEquals(2, storage.size());
    }

    @Test
    void findByUserId_findsCorrect_orEmpty() {
        storage.put(1L, trainee(1L, 10L, "A", LocalDate.of(1990, 1, 1)));
        storage.put(2L, trainee(2L, 20L, "B", LocalDate.of(1991, 2, 2)));

        assertTrue(inMemoryTraineeRepository.findByUserId(20L).isPresent());
        assertEquals(2L, inMemoryTraineeRepository.findByUserId(20L).get().getId());

        assertTrue(inMemoryTraineeRepository.findByUserId(30L).isEmpty());
    }

    @Test
    void deleteById_removesExisting_andNoOperationIfMissing() {
        storage.put(1L, trainee(1L, 10L, "A", LocalDate.of(1990, 1, 1)));
        storage.put(2L, trainee(2L, 20L, "B", LocalDate.of(1991, 2, 2)));

        inMemoryTraineeRepository.deleteById(1L);
        assertEquals(1, storage.size());
        assertFalse(storage.containsKey(1L));
        assertTrue(storage.containsKey(2L));

        inMemoryTraineeRepository.deleteById(42L);
        assertEquals(1, storage.size());
        assertTrue(storage.containsKey(2L));
    }

    @Test
    void save_generatesIncreasingIdsFromEmpty() {
        Trainee a = inMemoryTraineeRepository.save(trainee(null, 1L, "A", LocalDate.of(1990, 1, 1)));
        Trainee b = inMemoryTraineeRepository.save(trainee(null, 2L, "B", LocalDate.of(1991, 2, 2)));
        Trainee c = inMemoryTraineeRepository.save(trainee(null, 3L, "C", LocalDate.of(1992, 3, 3)));

        assertEquals(1L, a.getId());
        assertEquals(2L, b.getId());
        assertEquals(3L, c.getId());

        assertSame(a, storage.get(1L));
        assertSame(b, storage.get(2L));
        assertSame(c, storage.get(3L));
    }

    @Test
    void update_updatesOnlyMutableFields_whenExists() {
        Trainee existingTrainee = trainee(10L, 999L, "Old Address", LocalDate.of(1990, 1, 1));
        storage.put(10L, existingTrainee);

        Trainee incomingTrainee = trainee(10L, 111L, "New Address", LocalDate.of(2000, 12, 31));

        Trainee updated = inMemoryTraineeRepository.update(incomingTrainee);

        assertNotNull(updated);
        assertEquals(10L, updated.getId(), "id must stay the same");
        assertEquals(999L, updated.getUserId(), "userId must NOT change in update");
        assertEquals("New Address", updated.getAddress(), "address should update");
        assertEquals(LocalDate.of(2000, 12, 31), updated.getDateOfBirth(), "dateOfBirth should update");
        assertSame(updated, storage.get(10L), "updated object should be the one stored");
    }

    @Test
    void update_returnsNull_whenNotExists() {
        Trainee incomingTrainee = trainee(777L, 1L, "Ghost", LocalDate.of(1999, 9, 9));

        Trainee result = inMemoryTraineeRepository.update(incomingTrainee);

        assertNull(result);
        assertTrue(storage.isEmpty());
    }
}
