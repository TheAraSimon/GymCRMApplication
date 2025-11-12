package com.example.gymyou.repository;

import com.example.gymyou.model.Trainee;

import java.util.List;
import java.util.Optional;

public interface TraineeRepository {
    Trainee save(Trainee trainee);

    Optional<Trainee> findById(Long id);

    Optional<Trainee> findByUsername(String username);

    List<Trainee> findByFirstNameAndLastName (String firstName, String lastName);

    List<Trainee> findAll();

    void deleteById(Long id);

    Trainee update(Trainee trainee);
}
