package com.example.gymyou.repository.impl;

import com.example.gymyou.model.Trainee2Trainer;
import com.example.gymyou.repository.Trainee2TrainerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class InMemoryTrainee2TrainerRepository implements Trainee2TrainerRepository {

    private Map<Long, Trainee2Trainer> trainee2Trainers = new ConcurrentHashMap<>();

    private final AtomicLong idSequence = new AtomicLong(0L);

    @Autowired
    public void setStorage(@Qualifier("trainee2TrainerStorage") Map<Long, Trainee2Trainer> trainee2Trainers) {
        this.trainee2Trainers = trainee2Trainers;
        long max = trainee2Trainers.keySet().stream().mapToLong(Long::longValue).max().orElse(0L);
        this.idSequence.set(max);
    }

    @Override
    public Trainee2Trainer save(Trainee2Trainer trainee2Trainer) {
        log.debug("Call save in InMemoryTrainee2TrainerRepository. Trainee2Trainer is: {}", trainee2Trainer);
        if (trainee2Trainer.getId() == null) {
            long id = idSequence.incrementAndGet();
            while (trainee2Trainers.putIfAbsent(id, trainee2Trainer) != null) {
                id = idSequence.incrementAndGet();
            }
            trainee2Trainer.setId(id);
            return trainee2Trainer;
        }
        trainee2Trainers.put(trainee2Trainer.getId(), trainee2Trainer);
        return trainee2Trainer;
    }

    @Override
    public Optional<Trainee2Trainer> findById(Long id) {
        log.debug("Call findById in InMemoryTrainee2TrainerRepository. ID is: {}", id);
        return Optional.ofNullable(trainee2Trainers.get(id));
    }

    @Override
    public List<Trainee2Trainer> findAllByTraineeId(Long traineeId) {
        log.debug("Call findAllByTraineeId in InMemoryTrainee2TrainerRepository. TraineeId is: {}", traineeId);
        return trainee2Trainers.values().stream().filter(trainee2Trainer ->
                traineeId.equals(trainee2Trainer.getTraineeId())).collect(Collectors.toList());
    }

    @Override
    public List<Trainee2Trainer> findAllByTrainerId(Long trainerId) {
        log.debug("Call findAllByTrainerId in InMemoryTrainee2TrainerRepository. TrainerId is: {}", trainerId);
        return trainee2Trainers.values().stream().filter(trainee2Trainer ->
                trainerId.equals(trainee2Trainer.getTrainerId())).collect(Collectors.toList());
    }

    @Override
    public List<Trainee2Trainer> findAll() {
        log.debug("Call findAll in InMemoryTrainee2TrainerRepository.");
        return new ArrayList<>(trainee2Trainers.values());
    }

    @Override
    public void deleteByTraineeIdAndTrainerId(Long traineeId, Long trainerId) {
        log.debug("Call deleteByTraineeIdAndTrainerId in InMemoryTrainee2TrainerRepository. " +
                "TraineeId is: {}, trainerId is {}", traineeId, trainerId);
        Optional<Long> trainee2TrainerToDeleteId = trainee2Trainers.entrySet().stream()
                .filter(entry -> Objects.equals(entry.getValue().getTraineeId(), traineeId)
                        && Objects.equals(entry.getValue().getTrainerId(), trainerId))
                .map(Map.Entry::getKey).findFirst();
        trainee2TrainerToDeleteId.ifPresent(trainee2Trainer -> trainee2Trainers.remove(trainee2TrainerToDeleteId.get()));
    }

    @Override
    public void deleteById(Long id) {
        log.debug("Call deleteById in InMemoryTrainee2TrainerRepository. ID is: {}", id);
        Optional<Trainee2Trainer> trainee2TrainerToDelete = this.findById(id);
        trainee2TrainerToDelete.ifPresent(trainee2Trainer -> trainee2Trainers.remove(trainee2Trainer.getId()));
    }
}
