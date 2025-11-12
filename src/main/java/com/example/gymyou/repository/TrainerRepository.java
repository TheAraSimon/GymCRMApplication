package com.example.gymyou.repository;

import com.example.gymyou.model.Trainer;

import java.util.List;
import java.util.Optional;

public interface TrainerRepository {
    Trainer save(Trainer trainer);

    Optional<Trainer> findById(Long id);

    Optional<Trainer> findByUsername(String username);

    List<Trainer> findByFirstNameAndLastName (String firstName, String lastName);

    List<Trainer> findAll();

    void deleteById(Long id);

    Trainer update(Trainer trainer);
}
