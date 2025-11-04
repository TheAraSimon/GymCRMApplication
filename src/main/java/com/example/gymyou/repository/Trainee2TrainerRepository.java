package com.example.gymyou.repository;

import com.example.gymyou.model.Trainee2Trainer;

import java.util.List;
import java.util.Optional;

public interface Trainee2TrainerRepository {
    Trainee2Trainer save(Trainee2Trainer trainee2Trainer);

    Optional<Trainee2Trainer> findById(Long id);

    List<Trainee2Trainer> findAllByTraineeId(Long traineeId);

    List<Trainee2Trainer> findAllByTrainerId(Long trainerId);

    List<Trainee2Trainer> findAll();

    void deleteByTraineeIdAndTrainerId(Long traineeId, Long trainerId);

    void deleteById(Long id);
}
