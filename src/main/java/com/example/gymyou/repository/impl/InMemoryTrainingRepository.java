package com.example.gymyou.repository.impl;

import com.example.gymyou.exception.TrainingNotFoundException;
import com.example.gymyou.model.Training;
import com.example.gymyou.repository.TrainingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Slf4j
public class InMemoryTrainingRepository implements TrainingRepository {

    private Map<Long, Training> trainings;

    private final AtomicLong idSequence;

    public InMemoryTrainingRepository(@Qualifier("trainingStorage") Map<Long, Training> trainings) {
        this.trainings = trainings;
        long maxId = trainings.isEmpty() ? 0L : Collections.max(trainings.keySet());
        idSequence = new AtomicLong(maxId);
    }

    public void setStorage(@Qualifier("trainingStorage") Map<Long, Training> trainings) {
        this.trainings = trainings;
        long max = trainings.keySet().stream().mapToLong(Long::longValue).max().orElse(0L);
        this.idSequence.set(max);
    }

    @Override
    public Training save(Training training) {
        log.info("Call save in InMemoryTrainingRepository. Training is: {}", training);
        if (training.getId() == null) {
            long id = idSequence.incrementAndGet();
            training.setId(id);
        }
        trainings.put(training.getId(), training);
        return training;
    }

    @Override
    public Optional<Training> findById(Long id) {
        log.info("Call findById in InMemoryTrainingRepository. ID is: {}", id);
        return Optional.ofNullable(trainings.get(id));
    }

    @Override
    public List<Training> findAll() {
        log.info("Call findAll in InMemoryTrainingRepository.");
        return new ArrayList<>(trainings.values());
    }

    @Override
    public Training update(Training training) {
        log.info("Call update in InMemoryTrainingRepository. Training is: {}", training);
        Training existedTraining = this.findById(training.getId()).orElse(null);
        if (existedTraining == null) {
            log.info("Training not found for update: {}", training.getId());
            throw new TrainingNotFoundException(String.format("Training not found for update: %s", training.getId().toString()));
        }
        existedTraining.setTrainingDate(training.getTrainingDate());
        existedTraining.setTrainingName(training.getTrainingName());
        existedTraining.setTrainingType(training.getTrainingType());
        existedTraining.setTrainingDurationMinutes(training.getTrainingDurationMinutes());
        existedTraining.setTraineeId(training.getTraineeId());
        existedTraining.setTrainerId(training.getTrainerId());
        trainings.put(existedTraining.getId(), existedTraining);
        return existedTraining;
    }

    @Override
    public void deleteById(Long id) {
        log.info("Call deleteById in InMemoryTrainingRepository. ID is: {}", id);
        Training trainingToDelete = this.findById(id).orElse(null);
        if (trainingToDelete == null) {
            log.info("Training not found for delete: {}", id);
            throw new TrainingNotFoundException(String.format("Training not found for delete: %s", id.toString()));
        }
        trainings.remove(id);
    }
}
