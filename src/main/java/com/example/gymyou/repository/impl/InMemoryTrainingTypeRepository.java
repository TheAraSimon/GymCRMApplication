package com.example.gymyou.repository.impl;

import com.example.gymyou.model.TrainingType;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TrainingTypeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Slf4j
public class InMemoryTrainingTypeRepository implements TrainingTypeRepository {

    private Map<Long, TrainingType> trainingTypes = new ConcurrentHashMap<>();

    private final AtomicLong idSequence = new AtomicLong(0L);

    @Autowired
    public void setStorage(@Qualifier("trainingTypeStorage") Map<Long, TrainingType> trainingTypes) {
        this.trainingTypes = trainingTypes;
        long max = trainingTypes.keySet().stream().mapToLong(Long::longValue).max().orElse(0L);
        this.idSequence.set(max);
    }

    @Override
    public TrainingType save(TrainingType trainingType) {
        log.debug("Call save in InMemoryTrainingTypeRepository. TrainingType is: {}", trainingType);
        if (trainingType.getId() == null) {
            long id = idSequence.incrementAndGet();
            while (trainingTypes.putIfAbsent(id, trainingType) != null) {
                id = idSequence.incrementAndGet();
            }
            trainingType.setId(id);
            return trainingType;
        }
        trainingTypes.put(trainingType.getId(), trainingType);
        return trainingType;
    }

    @Override
    public Optional<TrainingType> findById(Long id) {
        log.debug("Call findById in InMemoryTrainingTypeRepository. ID is: {}", id);
        return Optional.ofNullable(trainingTypes.get(id));
    }

    @Override
    public Optional<TrainingType> findByName(TrainingTypeName trainingTypeName) {
        log.debug("Call findByName in InMemoryTrainingTypeRepository. TrainingTypeName is: {}", trainingTypeName);
        return trainingTypes.values().stream().filter(trainingType ->
                trainingTypeName.equals(trainingType.getTrainingTypeName())).findFirst();
    }

    @Override
    public List<TrainingType> findAll() {
        log.debug("Call findAll in InMemoryTrainingTypeRepository.");
        return new ArrayList<>(trainingTypes.values());
    }

    @Override
    public void deleteById(Long id) {
        log.debug("Call deleteById in InMemoryTrainingTypeRepository. ID is: {}", id);
        Optional<TrainingType> trainingTypeToDelete = this.findById(id);
        trainingTypeToDelete.ifPresent(trainingType -> trainingTypes.remove(trainingType.getId()));
    }
}
