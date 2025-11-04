package com.example.gymyou.repository.impl;

import com.example.gymyou.model.Training;
import com.example.gymyou.repository.TrainingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Slf4j
public class InMemoryTrainingRepository implements TrainingRepository {

    private Map<Long, Training> trainings = new ConcurrentHashMap<>();

    private final AtomicLong idSequence = new AtomicLong(0L);

    @Autowired
    public void setStorage(@Qualifier("trainingStorage") Map<Long, Training> trainings) {
        this.trainings = trainings;
        long max = trainings.keySet().stream().mapToLong(Long::longValue).max().orElse(0L);
        this.idSequence.set(max);
    }

    @Override
    public Training save(Training training) {
        log.debug("Call save in InMemoryTrainingRepository. Training is: {}", training);
        if (training.getId() == null) {
            long id = idSequence.incrementAndGet();
            while (trainings.putIfAbsent(id, training) != null) {
                id = idSequence.incrementAndGet();
            }
            training.setId(id);
            return training;
        }
        trainings.put(training.getId(), training);
        return training;
    }

    @Override
    public Optional<Training> findById(Long id) {
        log.debug("Call findById in InMemoryTrainingRepository. ID is: {}", id);
        return Optional.ofNullable(trainings.get(id));
    }

    @Override
    public List<Training> findAll() {
        log.debug("Call findAll in InMemoryTrainingRepository.");
        return new ArrayList<>(trainings.values());
    }

    @Override
    public Training update(Training training) {
        log.debug("Call update in InMemoryTrainingRepository. Training is: {}", training);
        Training existedTraining = this.findById(training.getId()).orElse(null);
        if (existedTraining != null) {
            existedTraining.setTrainingDate(training.getTrainingDate());
            existedTraining.setTrainingName(training.getTrainingName());
            existedTraining.setTrainingTypeId(training.getTrainingTypeId());
            existedTraining.setTrainingDurationMinutes(training.getTrainingDurationMinutes());
            existedTraining.setTraineeId(training.getTraineeId());
            existedTraining.setTrainerId(training.getTrainerId());
            trainings.put(existedTraining.getId(), existedTraining);
        }
        return existedTraining;
    }

    @Override
    public void deleteById(Long id) {
        log.debug("Call deleteById in InMemoryTrainingRepository. ID is: {}", id);
        Optional<Training> trainingToDelete = this.findById(id);
        trainingToDelete.ifPresent(training -> trainings.remove(training.getId()));
    }
}
