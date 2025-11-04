package com.example.gymyou.repository;

import com.example.gymyou.model.User;
import com.example.gymyou.repository.impl.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryUserRepositoryTest {
    private InMemoryUserRepository inMemoryUserRepository;
    private Map<Long, User> storage;

    @BeforeEach
    void setUp() {
        inMemoryUserRepository = new InMemoryUserRepository();
        storage = new ConcurrentHashMap<>();
        inMemoryUserRepository.setStorage(storage);
    }

    private User user(Long id, String username, String first, String last, boolean active) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setFirstName(first);
        user.setLastName(last);
        user.setActive(active);
        return user;
    }

    @Test
    void save_assignsId_whenNull_andStoresEntity() {
        User user = user(null, "pparker", "Peter", "Parker", true);

        User savedUSer = inMemoryUserRepository.save(user);

        assertNotNull(savedUSer.getId(), "id must be assigned");
        assertEquals("pparker", savedUSer.getUsername());
        assertSame(savedUSer, storage.get(savedUSer.getId()), "object should be stored in storage map");
    }

    @Test
    void save_preservesId_whenProvided_andOverwrites() {
        User existingUser = user(5L, "old", "Old", "Name", true);
        storage.put(5L, existingUser);

        User updatedUser = user(5L, "newUser", "New", "Name", false);

        User result = inMemoryUserRepository.save(updatedUser);

        assertEquals(5L, result.getId());
        assertEquals("newUser", result.getUsername());
        assertFalse(result.isActive());
        assertSame(updatedUser, storage.get(5L));
    }

    @Test
    void setStorage_setsSequenceToMaxExistingId() {
        Map<Long, User> preStorage = new ConcurrentHashMap<>();
        preStorage.put(5L, user(5L, "u5", "A", "B", true));
        preStorage.put(20L, user(20L, "u20", "C", "D", false));

        inMemoryUserRepository.setStorage(preStorage);

        User newUser = user(null, "uX", "E", "F", true);
        User savedUser = inMemoryUserRepository.save(newUser);

        assertEquals(21L, savedUser.getId());
        assertSame(savedUser, preStorage.get(21L));
    }

    @Test
    void findById_returnsPresentWhenExists_andEmptyOtherwise() {
        storage.put(1L, user(1L, "u1", "A", "B", true));

        assertTrue(inMemoryUserRepository.findById(1L).isPresent());
        assertTrue(inMemoryUserRepository.findById(2L).isEmpty());
    }

    @Test
    void findByUsername_returnsPresentWhenExists_andEmptyOtherwise() {
        storage.put(10L, user(10L, "unique.user", "A", "B", true));

        assertTrue(inMemoryUserRepository.findByUsername("unique.user").isPresent());
        assertTrue(inMemoryUserRepository.findByUsername("missing").isEmpty());
    }

    @Test
    void findByFirstNameAndLastName_matchesCaseInsensitive_andFiltersInvalidArgs() {
        storage.put(1L, user(1L, "u1", "Peter", "Parker", true));
        storage.put(2L, user(2L, "u2", "peter", "parker", false));
        storage.put(3L, user(3L, "u3", "Miles", "Morales", true));

        List<User> userList = inMemoryUserRepository.findByFirstNameAndLastName("  PETER ", " parker ");
        assertEquals(2, userList.size());
        assertTrue(userList.stream().allMatch(user -> user.getFirstName().equalsIgnoreCase("peter")
                && user.getLastName().equalsIgnoreCase("parker")));

        assertTrue(inMemoryUserRepository.findByFirstNameAndLastName(null, "Parker").isEmpty());
        assertTrue(inMemoryUserRepository.findByFirstNameAndLastName("Peter", null).isEmpty());
        assertTrue(inMemoryUserRepository.findByFirstNameAndLastName("  ", "Parker").isEmpty());
        assertTrue(inMemoryUserRepository.findByFirstNameAndLastName("Peter", "   ").isEmpty());
    }

    @Test
    void findAll_returnsSnapshot_copyNotBacked() {
        storage.put(1L, user(1L, "u1", "A", "B", true));
        storage.put(2L, user(2L, "u2", "C", "D", false));

        List<User> userList = inMemoryUserRepository.findAll();
        assertEquals(2, userList.size());

        userList.clear();
        assertEquals(2, inMemoryUserRepository.findAll().size(), "underlying storage must not be affected");
        assertEquals(2, storage.size());
    }

    @Test
    void findAllActive_returnsOnlyActive() {
        storage.put(1L, user(1L, "u1", "A", "B", true));
        storage.put(2L, user(2L, "u2", "C", "D", false));
        storage.put(3L, user(3L, "u3", "E", "F", true));

        List<User> userList = inMemoryUserRepository.findAllActive();

        assertEquals(2, userList.size());
        assertTrue(userList.stream().allMatch(User::isActive));
    }

    @Test
    void update_updatesOnlyActiveFlag_andNoOperationIfMissing() {
        User originalUser = user(1L, "pparker", "Peter", "Parker", true);
        storage.put(1L, originalUser);

        User incomingUser = user(1L, "changedUsername", "ChangedFirst", "ChangedLast", false);

        User updatedUser = inMemoryUserRepository.update(incomingUser);

        assertNotNull(updatedUser);
        assertEquals("pparker", updatedUser.getUsername());
        assertEquals("Peter", updatedUser.getFirstName());
        assertEquals("Parker", updatedUser.getLastName());
        assertFalse(updatedUser.isActive());

        assertSame(updatedUser, storage.get(1L));

        int beforeSize = storage.size();
        User missingUser = user(999L, "x", "y", "z", true);
        User result = inMemoryUserRepository.update(missingUser);
        assertNull(result);
        assertEquals(beforeSize, storage.size());
    }

    @Test
    void deleteById_removesExisting_andNoOperationIfMissing() {
        storage.put(1L, user(1L, "u1", "A", "B", true));
        storage.put(2L, user(2L, "u2", "C", "D", false));

        inMemoryUserRepository.deleteById(1L);
        assertEquals(1, storage.size());
        assertFalse(storage.containsKey(1L));
        assertTrue(storage.containsKey(2L));

        inMemoryUserRepository.deleteById(42L);
        assertEquals(1, storage.size());
        assertTrue(storage.containsKey(2L));
    }

    @Test
    void save_generatesIncreasingIdsFromEmpty() {
        User a = inMemoryUserRepository.save(user(null, "u1", "A", "B", true));
        User b = inMemoryUserRepository.save(user(null, "u2", "C", "D", false));
        User c = inMemoryUserRepository.save(user(null, "u3", "E", "F", true));

        assertEquals(1L, a.getId());
        assertEquals(2L, b.getId());
        assertEquals(3L, c.getId());

        assertSame(a, storage.get(1L));
        assertSame(b, storage.get(2L));
        assertSame(c, storage.get(3L));
    }
}
