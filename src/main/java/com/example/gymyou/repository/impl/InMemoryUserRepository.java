package com.example.gymyou.repository.impl;

import com.example.gymyou.model.User;
import com.example.gymyou.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Slf4j
public class InMemoryUserRepository implements UserRepository {

    private Map<Long, User> users = new ConcurrentHashMap<>();

    private final AtomicLong idSequence = new AtomicLong(0L);

    @Autowired
    public void setStorage(@Qualifier("userStorage") Map<Long, User> users) {
        this.users = users;
        long max = users.keySet().stream().mapToLong(Long::longValue).max().orElse(0L);
        this.idSequence.set(max);
    }

    @Override
    public User save(User user) {
        log.debug("Call save in InMemoryUserRepository. User is: {}", user);
        if (user.getId() == null) {
            long id = idSequence.incrementAndGet();
            while (users.putIfAbsent(id, user) != null) {
                id = idSequence.incrementAndGet();
            }
            user.setId(id);
            return user;
        }
        users.put(user.getId(), user);
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        log.debug("Call findById in InMemoryUserRepository. ID is: {}", id);
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        log.debug("Call findByUsername in InMemoryUserRepository. Username is: {}", username);
        return users.values().stream().filter(user -> username.equals(user.getUsername())).findFirst();
    }

    @Override
    public List<User> findByFirstNameAndLastName(String firstName, String lastName) {
        log.debug("Call findByFirstNameAndLastName in InMemoryUserRepository. FirstName is: {}, " +
                "lastname is {}", firstName, lastName);
        if (firstName == null || lastName == null) return Collections.emptyList();
        final String trimmedFirstName = firstName.trim();
        final String trimmedLastName = lastName.trim();
        if (trimmedFirstName.isEmpty() || trimmedLastName.isEmpty()) return Collections.emptyList();

        return users.values().stream()
                .filter(user -> user.getFirstName().equalsIgnoreCase(trimmedFirstName)
                        && user.getLastName().equalsIgnoreCase(trimmedLastName))
                .toList();
    }

    @Override
    public List<User> findAll() {
        log.debug("Call findAll in InMemoryUserRepository.");
        return new ArrayList<>(users.values());
    }

    @Override
    public List<User> findAllActive() {
        log.debug("Call findAllActive in InMemoryUserRepository.");
        List<User> activeUsers = new ArrayList<>();
        for (User user : users.values()) {
            if (user.isActive()) {
                activeUsers.add(user);
            }
        }
        return activeUsers;
    }


    @Override
    public User update(User user) {
        log.debug("Call update in InMemoryUserRepository. User is: {}", user);
        User existedUser = this.findById(user.getId()).orElse(null);
        if (existedUser != null) {
            existedUser.setActive(user.isActive());
            // the other fields should not be updated
            users.put(existedUser.getId(), existedUser);
        }
        return existedUser;
    }

    @Override
    public void deleteById(Long id) {
        log.debug("Call deleteById in InMemoryUserRepository. ID is: {}", id);
        Optional<User> userToDelete = this.findById(id);
        userToDelete.ifPresent(user -> users.remove(user.getId()));
    }
}
