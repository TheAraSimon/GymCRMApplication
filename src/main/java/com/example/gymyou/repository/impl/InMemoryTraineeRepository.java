package com.example.gymyou.repository.impl;

import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.repository.TraineeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Slf4j
public class InMemoryTraineeRepository implements TraineeRepository {

    private final Map<Long, Trainee> trainees;

    private final AtomicLong idSequence;

    @Autowired
    public InMemoryTraineeRepository(@Qualifier("traineeStorage") Map<Long, Trainee> trainees) {
        this.trainees = trainees;
        long maxId = trainees.isEmpty() ? 0L : Collections.max(trainees.keySet());
        idSequence = new AtomicLong(maxId);
    }

    @Override
    public Trainee save(Trainee trainee) {
        log.info("Call save in InMemoryTraineeRepository. Trainee is: {}", trainee);
        if (trainee.getId() == null) {
            long id = idSequence.incrementAndGet();
            trainee.setId(id);
        }
        trainees.put(trainee.getId(), trainee);
        return trainee;
    }

    @Override
    public Optional<Trainee> findById(Long id) {
        log.info("Call findById in InMemoryTraineeRepository. ID is: {}", id);
        return Optional.ofNullable(trainees.get(id));
    }

    @Override
    public Optional<Trainee> findByUsername(String username) {
        log.info("Call findByUsername in InMemoryTraineeRepository. Username is: {}", username);
        return trainees.values().stream()
                .filter(trainee -> username.equals(trainee.getUsername()))
                .findFirst();
    }

    @Override
    public List<Trainee> findByFirstNameAndLastName(String firstName, String lastName) {
        log.info("Call findByFirstNameAndLastName in InMemoryTraineeRepository. FirstName is: {}, lastname is {}", firstName, lastName);
        if (firstName == null || lastName == null) {
            return Collections.emptyList();
        }
        String trimmedFirstName = firstName.trim();
        String trimmedLastName = lastName.trim();
        if (trimmedFirstName.isEmpty() || trimmedLastName.isEmpty()) {
            return Collections.emptyList();
        }
        return trainees.values().stream()
                .filter(user -> user.getFirstName().equalsIgnoreCase(trimmedFirstName)
                        && user.getLastName().equalsIgnoreCase(trimmedLastName))
                .toList();
    }

    @Override
    public List<Trainee> findAll() {
        log.info("Call findAll in InMemoryTraineeRepository.");
        return new ArrayList<>(trainees.values());
    }

    @Override
    public void deleteById(Long id) {
        log.info("Call deleteById in InMemoryTraineeRepository. ID is: {}", id);
        Trainee traineeToDelete = this.findById(id).orElse(null);
        if (traineeToDelete == null) {
            log.info("Trainee not found for delete: {}", id);
            throw new TraineeNotFoundException(String.format("Trainee not found for update: %s", id.toString()));
        }
        trainees.remove(id);
    }

    @Override
    public Trainee update(Trainee trainee) {
        log.info("Call update in InMemoryTraineeRepository. Trainee is: {}", trainee);
        Trainee existedTrainee = this.findById(trainee.getId()).orElse(null);
        if (existedTrainee == null) {
            log.info("Trainee not found for update: {}", trainee.getId());
            throw new TraineeNotFoundException(String.format("Trainee not found for update: %s", trainee.getId().toString()));
        }
        existedTrainee.setActive(trainee.isActive());
        existedTrainee.setAddress(trainee.getAddress());
        existedTrainee.setDateOfBirth(trainee.getDateOfBirth());
        // the other fields should not be updated
        trainees.put(existedTrainee.getId(), existedTrainee);
        return existedTrainee;
    }
}
