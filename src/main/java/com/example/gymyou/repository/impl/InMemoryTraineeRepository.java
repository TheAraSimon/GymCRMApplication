package com.example.gymyou.repository.impl;

import com.example.gymyou.model.Trainee;
import com.example.gymyou.repository.TraineeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Slf4j
public class InMemoryTraineeRepository implements TraineeRepository {

    private Map<Long, Trainee> trainees = new ConcurrentHashMap<>();

    private final AtomicLong idSequence = new AtomicLong(0L);

    @Autowired
    public void setStorage(@Qualifier("traineeStorage") Map<Long, Trainee> trainees) {
        this.trainees = trainees;
        long max = trainees.keySet().stream().mapToLong(Long::longValue).max().orElse(0L);
        this.idSequence.set(max);
    }

    @Override
    public Trainee save(Trainee trainee) {
        log.debug("Call save in InMemoryTraineeRepository. Trainee is: {}", trainee);
        if (trainee.getId() == null) {
            long id = idSequence.incrementAndGet();
            while (trainees.putIfAbsent(id, trainee) != null) {
                id = idSequence.incrementAndGet();
            }
            trainee.setId(id);
            return trainee;
        }
        trainees.put(trainee.getId(), trainee);
        return trainee;
    }

    @Override
    public Optional<Trainee> findById(Long id) {
        log.debug("Call findById in InMemoryTraineeRepository. ID is: {}", id);
        return Optional.ofNullable(trainees.get(id));
    }

    @Override
    public Optional<Trainee> findByUserId(Long userId) {
        log.debug("Call findByUserId in InMemoryTraineeRepository. UserID is: {}", userId);
        return trainees.values().stream().filter(trainee -> userId.equals(trainee.getUserId())).findFirst();
    }

    @Override
    public List<Trainee> findAll() {
        log.debug("Call findAll in InMemoryTraineeRepository.");
        return new ArrayList<>(trainees.values());
    }

    @Override
    public void deleteById(Long id) {
        log.debug("Call deleteById in InMemoryTraineeRepository. ID is: {}", id);
        Optional<Trainee> traineeToDelete = this.findById(id);
        traineeToDelete.ifPresent(trainee -> trainees.remove(trainee.getId()));
    }

    @Override
    public Trainee update(Trainee trainee) {
        log.debug("Call update in InMemoryTraineeRepository. Trainee is: {}", trainee);
        Trainee existedTrainee = this.findById(trainee.getId()).orElse(null);
        if (existedTrainee != null) {
            existedTrainee.setAddress(trainee.getAddress());
            existedTrainee.setDateOfBirth(trainee.getDateOfBirth());
            // the other fields should not be updated
            trainees.put(existedTrainee.getId(), existedTrainee);
        }
        return existedTrainee;
    }
}
