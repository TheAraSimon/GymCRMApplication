package com.example.gymyou.repository;

import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.repository.impl.InMemoryTraineeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryTraineeRepositoryTest {
    private InMemoryTraineeRepository inMemoryTraineeRepository;
    private Map<Long, Trainee> storage;

    @BeforeEach
    void setUp() {
        storage = new ConcurrentHashMap<>();
        inMemoryTraineeRepository = new InMemoryTraineeRepository(storage);
    }

    private Trainee trainee(Long id,
                            String username,
                            String firstName,
                            String lastName,
                            boolean active,
                            String address,
                            LocalDate dateOfBirth) {
        Trainee trainee = new Trainee();
        trainee.setId(id);
        trainee.setUsername(username);
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setActive(active);
        trainee.setAddress(address);
        trainee.setDateOfBirth(dateOfBirth);
        return trainee;
    }

    @Test
    void givenTraineeWithoutId_whenSaved_thenIdAssignedAndStored() {
        Trainee trainee = trainee(null, "Peter.Parker", "Peter", "Parker", true, "Addr 1", LocalDate.of(1990, 1, 1));

        Trainee savedTrainee = inMemoryTraineeRepository.save(trainee);

        assertNotNull(savedTrainee.getId(), "id must be assigned");
        assertEquals("Addr 1", savedTrainee.getAddress());
        assertEquals(LocalDate.of(1990, 1, 1), savedTrainee.getDateOfBirth());
        assertSame(savedTrainee, storage.get(savedTrainee.getId()), "object should be stored in storage map");
    }

    @Test
    void givenTraineeWithId_whenSaved_thenOverwrittenInStorage() {
        storage.put(5L, trainee(5L, "oldUser", "Old", "Name", true, "Old Addr", LocalDate.of(1980, 1, 1)));
        Trainee updatedTrainee = trainee(5L, "newUser", "New", "Name", false, "New Addr", LocalDate.of(1985, 5, 5));

        Trainee result = inMemoryTraineeRepository.save(updatedTrainee);

        assertEquals(5L, result.getId());
        assertEquals("New Addr", result.getAddress());
        assertEquals(LocalDate.of(1985, 5, 5), result.getDateOfBirth());
        assertSame(updatedTrainee, storage.get(5L));
    }


    @Test
    void givenStorage_whenFindById_thenReturnsOptionalCorrectly() {
        storage.put(1L, trainee(1L, "X.Y", "X", "Y", true, "X", LocalDate.of(1990, 1, 1)));

        assertTrue(inMemoryTraineeRepository.findById(1L).isPresent());
        assertTrue(inMemoryTraineeRepository.findById(2L).isEmpty());
    }

    @Test
    void givenStorage_whenFindAll_thenReturnsIndependentCopy() {
        storage.put(1L, trainee(1L, "A.B", "A", "B", true, "X", LocalDate.of(1990, 1, 1)));
        storage.put(2L, trainee(2L, "C.D", "C", "D", false, "Y", LocalDate.of(1991, 2, 2)));

        List<Trainee> traineeList = inMemoryTraineeRepository.findAll();
        assertEquals(2, traineeList.size());

        traineeList.clear();
        assertEquals(2, inMemoryTraineeRepository.findAll().size());
        assertEquals(2, storage.size());
    }

    @Test
    void givenStorage_whenDeleteById_thenRemovesExisting_orThrowsWhenMissing() {
        storage.put(1L, trainee(1L, "u1", "A", "B", true, "A", LocalDate.of(1990, 1, 1)));
        storage.put(2L, trainee(2L, "u2", "C", "D", false, "B", LocalDate.of(1991, 2, 2)));

        inMemoryTraineeRepository.deleteById(1L);
        assertEquals(1, storage.size());
        assertFalse(storage.containsKey(1L));
        assertTrue(storage.containsKey(2L));

        assertThrows(TraineeNotFoundException.class, () -> inMemoryTraineeRepository.deleteById(42L));
        assertEquals(1, storage.size());
        assertTrue(storage.containsKey(2L));
    }

    @Test
    void givenEmptyStorage_whenMultipleSaves_thenIdsIncrementSequentially() {
        Trainee a = inMemoryTraineeRepository.save(trainee(null, "u1", "A", "B", true, "A", LocalDate.of(1990, 1, 1)));
        Trainee b = inMemoryTraineeRepository.save(trainee(null, "u2", "C", "D", false, "B", LocalDate.of(1991, 2, 2)));
        Trainee c = inMemoryTraineeRepository.save(trainee(null, "u3", "E", "F", true, "C", LocalDate.of(1992, 3, 3)));

        assertEquals(1L, a.getId());
        assertEquals(2L, b.getId());
        assertEquals(3L, c.getId());

        assertSame(a, storage.get(1L));
        assertSame(b, storage.get(2L));
        assertSame(c, storage.get(3L));
    }

    @Test
    void givenExistingTrainee_whenUpdate_thenOnlyMutableFieldsChange() {
        Trainee existingTrainee = trainee(10L, "origU", "Peter", "Parker", true, "Old Address", LocalDate.of(1990, 1, 1));
        storage.put(10L, existingTrainee);

        Trainee incomingTrainee = trainee(10L, "changedU", "ChangedFirst", "ChangedLast", false,
                "New Address", LocalDate.of(2000, 12, 31));

        Trainee updatedTrainee = inMemoryTraineeRepository.update(incomingTrainee);

        assertNotNull(updatedTrainee);
        assertEquals(10L, updatedTrainee.getId(), "id must stay the same");
        assertEquals("New Address", updatedTrainee.getAddress(), "address should update");
        assertEquals(LocalDate.of(2000, 12, 31), updatedTrainee.getDateOfBirth(), "dateOfBirth should update");
        assertFalse(updatedTrainee.isActive(), "active should update");
        assertEquals("origU", updatedTrainee.getUsername());
        assertEquals("Peter", updatedTrainee.getFirstName());
        assertEquals("Parker", updatedTrainee.getLastName());

        assertSame(updatedTrainee, storage.get(10L), "updated object should be the one stored");
    }

    @Test
    void givenMissingTrainee_whenUpdate_thenThrowsNotFound() {
        Trainee incomingTrainee = trainee(777L, "ghost", "X", "Y", true, "Ghost", LocalDate.of(1999, 9, 9));

        assertThrows(TraineeNotFoundException.class, () -> inMemoryTraineeRepository.update(incomingTrainee));
        assertTrue(storage.isEmpty());
    }

    @Test
    void givenStorage_whenFindByUsername_thenReturnsExpectedResult() {
        storage.put(1L, trainee(1L, "user.one", "A", "B", true, "A", LocalDate.of(1990, 1, 1)));
        storage.put(2L, trainee(2L, "user.two", "C", "D", false, "B", LocalDate.of(1991, 2, 2)));

        assertTrue(inMemoryTraineeRepository.findByUsername("user.two").isPresent());
        assertEquals(2L, inMemoryTraineeRepository.findByUsername("user.two").get().getId());

        assertTrue(inMemoryTraineeRepository.findByUsername("missing").isEmpty());
    }

    @Test
    void givenStorage_whenFindByFirstNameAndLastName_thenMatchesCaseInsensitive_andFiltersInvalidArgs() {
        storage.put(1L, trainee(1L, "u1", "Peter", "Parker", true, "A", LocalDate.of(1990, 1, 1)));
        storage.put(2L, trainee(2L, "u2", "peter", "parker", false, "B", LocalDate.of(1991, 2, 2)));
        storage.put(3L, trainee(3L, "u3", "Miles", "Morales", true, "C", LocalDate.of(1992, 3, 3)));

        List<Trainee> traineeList = inMemoryTraineeRepository.findByFirstNameAndLastName("  PETER ", " parker ");
        assertEquals(2, traineeList.size());
        assertTrue(traineeList.stream().allMatch(trainee -> trainee.getFirstName().equalsIgnoreCase("peter")
                && trainee.getLastName().equalsIgnoreCase("parker")));

        assertTrue(inMemoryTraineeRepository.findByFirstNameAndLastName(null, "Parker").isEmpty());
        assertTrue(inMemoryTraineeRepository.findByFirstNameAndLastName("Peter", null).isEmpty());
        assertTrue(inMemoryTraineeRepository.findByFirstNameAndLastName("  ", "Parker").isEmpty());
        assertTrue(inMemoryTraineeRepository.findByFirstNameAndLastName("Peter", "   ").isEmpty());
    }
}
