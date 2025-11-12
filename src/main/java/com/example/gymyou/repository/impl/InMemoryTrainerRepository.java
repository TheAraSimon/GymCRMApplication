package com.example.gymyou.repository.impl;

import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.repository.TrainerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Slf4j
public class InMemoryTrainerRepository implements TrainerRepository {

    private final Map<Long, Trainer> trainers;

    private final AtomicLong idSequence;

    public InMemoryTrainerRepository(@Qualifier("trainerStorage") Map<Long, Trainer> trainers) {
        this.trainers = trainers;
        long maxId = trainers.isEmpty() ? 0L : Collections.max(trainers.keySet());
        idSequence = new AtomicLong(maxId);
    }

    @Override
    public Trainer save(Trainer trainer) {
        log.info("Call save in InMemoryTrainerRepository. Trainer is: {}", trainer);
        if (trainer.getId() == null) {
            long id = idSequence.incrementAndGet();
            trainer.setId(id);
        }
        trainers.put(trainer.getId(), trainer);
        return trainer;
    }

    @Override
    public Optional<Trainer> findById(Long id) {
        log.info("Call findById in InMemoryTrainerRepository. ID is: {}", id);
        return Optional.ofNullable(trainers.get(id));
    }

    @Override
    public Optional<Trainer> findByUsername(String username) {
        log.info("Call findByUsername in InMemoryTrainerRepository. Username is: {}", username);
        return trainers.values().stream()
                .filter(trainer -> username.equals(trainer.getUsername()))
                .findFirst();
    }

    @Override
    public List<Trainer> findByFirstNameAndLastName(String firstName, String lastName) {
        log.info("Call findByFirstNameAndLastName in InMemoryTrainerRepository. FirstName is: {}, lastname is {}", firstName, lastName);
        if (firstName == null || lastName == null) {
            return Collections.emptyList();
        }
        String trimmedFirstName = firstName.trim();
        String trimmedLastName = lastName.trim();
        if (trimmedFirstName.isEmpty() || trimmedLastName.isEmpty()) {
            return Collections.emptyList();
        }
        return trainers.values().stream()
                .filter(user -> user.getFirstName().equalsIgnoreCase(trimmedFirstName)
                        && user.getLastName().equalsIgnoreCase(trimmedLastName))
                .toList();
    }

    @Override
    public List<Trainer> findAll() {
        log.info("Call findAll in InMemoryTrainerRepository.");
        return new ArrayList<>(trainers.values());
    }

    @Override
    public void deleteById(Long id) {
        log.info("Call deleteById in InMemoryTrainerRepository. ID is: {}", id);
        Trainer trainerToDelete = this.findById(id).orElse(null);
        if (trainerToDelete == null) {
            log.info("Trainer not found for delete: {}", id);
            throw new TrainerNotFoundException(String.format("Trainer not found for update: %s", id.toString()));
        }
        trainers.remove(id);
    }

    @Override
    public Trainer update(Trainer trainer) {
        log.info("Call update in InMemoryTrainerRepository. Trainer is: {}", trainer);
        Trainer existedTrainer = this.findById(trainer.getId()).orElse(null);
        if (existedTrainer == null) {
            log.info("Trainer not found for update: {}", trainer.getId());
            throw new TrainerNotFoundException(String.format("Trainer not found for update: %s", trainer.getId().toString()));
        }
        existedTrainer.setActive(trainer.isActive());
        existedTrainer.setSpecialization(trainer.getSpecialization());
        // the other fields should not be updated
        trainers.put(existedTrainer.getId(), existedTrainer);
        return existedTrainer;
    }
}
