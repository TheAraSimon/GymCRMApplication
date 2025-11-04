package com.example.gymyou.repository.impl;

import com.example.gymyou.model.Trainer;
import com.example.gymyou.repository.TrainerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Slf4j
public class InMemoryTrainerRepository implements TrainerRepository {

    private Map<Long, Trainer> trainers = new ConcurrentHashMap<>();

    private final AtomicLong idSequence = new AtomicLong(0L);

    @Autowired
    public void setStorage(@Qualifier("trainerStorage") Map<Long, Trainer> trainers) {
        this.trainers = trainers;
        long max = trainers.keySet().stream().mapToLong(Long::longValue).max().orElse(0L);
        this.idSequence.set(max);
    }

    @Override
    public Trainer save(Trainer trainer) {
        log.debug("Call save in InMemoryTrainerRepository. Trainer is: {}", trainer);
        if (trainer.getId() == null) {
            long id = idSequence.incrementAndGet();
            while (trainers.putIfAbsent(id, trainer) != null) {
                id = idSequence.incrementAndGet();
            }
            trainer.setId(id);
            return trainer;
        }
        trainers.put(trainer.getId(), trainer);
        return trainer;
    }

    @Override
    public Optional<Trainer> findById(Long id) {
        log.debug("Call findById in InMemoryTrainerRepository. ID is: {}", id);
        return Optional.ofNullable(trainers.get(id));
    }

    @Override
    public Optional<Trainer> findByUserId(Long userId) {
        log.debug("Call findByUserId in InMemoryTrainerRepository. UserID is: {}", userId);
        return trainers.values().stream().filter(trainer -> userId.equals(trainer.getUserId())).findFirst();
    }

    @Override
    public List<Trainer> findAll() {
        log.debug("Call findAll in InMemoryTrainerRepository.");
        return new ArrayList<>(trainers.values());
    }

    @Override
    public void deleteById(Long id) {
        log.debug("Call deleteById in InMemoryTrainerRepository. ID is: {}", id);
        Optional<Trainer> trainerToDelete = this.findById(id);
        trainerToDelete.ifPresent(user -> trainers.remove(user.getId()));
    }

    @Override
    public Trainer update(Trainer trainer) {
        log.debug("Call update in InMemoryTrainerRepository. Trainer is: {}", trainer);
        Trainer existedTrainer = this.findById(trainer.getId()).orElse(null);
        if (existedTrainer != null) {
            existedTrainer.setSpecializationTypeId(trainer.getSpecializationTypeId());
            // the other fields should not be updated
            trainers.put(existedTrainer.getId(), existedTrainer);
        }
        return existedTrainer;
    }
}
