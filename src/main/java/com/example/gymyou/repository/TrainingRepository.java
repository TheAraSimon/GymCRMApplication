package com.example.gymyou.repository;

import com.example.gymyou.model.Training;

import java.util.List;
import java.util.Optional;

public interface TrainingRepository {
    Training save(Training training);

    Optional<Training> findById(Long id);

    List<Training> findAll();

    Training update(Training training);

    void deleteById(Long id);
}
