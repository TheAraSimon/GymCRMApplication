package com.example.gymyou.repository;

import com.example.gymyou.model.TrainingType;
import com.example.gymyou.model.TrainingTypeName;

import java.util.List;
import java.util.Optional;

public interface TrainingTypeRepository {
    TrainingType save(TrainingType trainingType);

    Optional<TrainingType> findById(Long id);

    Optional<TrainingType> findByName(TrainingTypeName trainingTypeName);

    List<TrainingType> findAll();

    void deleteById(Long id);
}
