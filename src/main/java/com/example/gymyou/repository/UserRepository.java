package com.example.gymyou.repository;

import com.example.gymyou.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    List<User> findByFirstNameAndLastName (String firstName, String lastName);

    List<User> findAll();

    List<User> findAllActive();

    User update(User user);

    void deleteById(Long id);
}
