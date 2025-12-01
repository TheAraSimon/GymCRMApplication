package com.example.gymyou.service.trainee;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.service.Mappers;
import com.example.gymyou.util.UsernamePasswordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TraineeServiceWithoutPasswordImpl implements TraineeServiceWithoutPassword {

    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final UsernamePasswordService usernamePasswordService;
    private final Mappers mappers;

    @Override
    @Transactional
    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        log.info("Creating trainee {} {}", firstName, lastName);
        TraineeEntity traineeEntity = new TraineeEntity();
        traineeEntity.setFirstName(firstName);
        traineeEntity.setLastName(lastName);
        traineeEntity.setUsername(usernamePasswordService.generateUsername(firstName, lastName));
        traineeEntity.setPassword(usernamePasswordService.generatePassword());
        traineeEntity.setActive(true);
        traineeEntity.setDateOfBirth(dateOfBirth);
        traineeEntity.setAddress(address);
        return mappers.mapTraineeEntityToTrainee(traineeRepository.save(traineeEntity));
    }

    @Override
    @Transactional(readOnly = true)
    public Trainee getTraineeByUsername(String username) {
        log.info("Getting trainee by username {}", username);
        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainee not found for selectByUsername: {}", username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for selectByUsername: %s", username));
                });
        return mappers.mapTraineeEntityToTrainee(traineeEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Trainer> getTraineesTrainersList(String username) {
        log.info("Getting list of trainers of trainee by username {}", username);

        TraineeEntity traineeEntity = traineeRepository.findWithTrainersByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainee not found for getting trainers: {}", username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for getting trainers: %s", username));
                });

        return traineeEntity.getTrainers().stream()
                .map(mappers::mapTrainerEntityToTrainer)
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public Trainee update(String username, LocalDate dateOfBirth, String address, Boolean isActive) {
        log.info("Updating trainee by username {}", username);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainee not found for update: {}", username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for update: %s", username));
                });

        Optional.ofNullable(isActive)
                .ifPresent(traineeEntity::setActive);
        Optional.ofNullable(dateOfBirth)
                .ifPresent(traineeEntity::setDateOfBirth);
        Optional.ofNullable(address)
                .ifPresent(traineeEntity::setAddress);
        return mappers.mapTraineeEntityToTrainee(traineeRepository.save(traineeEntity));
    }

    @Override
    @Transactional
    public void changePassword(String username, String newPassword) {
        log.info("Changing password of username {}", username);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainee not found for changing password: {}", username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for changing password: %s", username));
                });

        traineeEntity.setPassword(newPassword);
        traineeRepository.save(traineeEntity);
    }

    @Override
    @Transactional
    public void activate(String username) {
        log.info("Activating trainee by username {}", username);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainee not found for activating: {}", username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for activating: %s", username));
                });

        if (traineeEntity.isActive()) {
            log.info("Trainee {} is already active", username);
            throw new IllegalStateException(String.format("Trainee %s is already active", username));
        }

        traineeEntity.setActive(true);
        traineeRepository.save(traineeEntity);
    }

    @Override
    @Transactional
    public void deactivate(String username) {
        log.info("Deactivating trainee by username {}", username);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainee not found for deactivating: {}", username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for deactivating: %s", username));
                });

        if (!traineeEntity.isActive()) {
            log.info("Trainee {} is already inactive", username);
            throw new IllegalStateException(String.format("Trainee %s is already inactive", username));
        }

        traineeEntity.setActive(false);
        traineeRepository.save(traineeEntity);
    }

    @Override
    @Transactional
    public void deleteByUsername(String username) {
        log.info("Deleting trainee by username {}", username);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainee not found for deleting: {}", username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for deleting: %s", username));
                });

        traineeRepository.delete(traineeEntity);
    }

    @Override
    @Transactional
    public void updateTrainersOfTrainee(String traineeUsername, List<String> newTrainersList) {
        log.info("Updating list of trainers of trainee by username {}", traineeUsername);

        TraineeEntity traineeEntity = traineeRepository.findWithTrainersByUsername(traineeUsername)
                .orElseThrow(() -> {
                    log.info("Trainee not found for updating trainers: {}", traineeUsername);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for updating trainers: %s", traineeUsername));
                });

        Set<TrainerEntity> newSetOfTrainers = (newTrainersList == null || newTrainersList.isEmpty())
                ? new LinkedHashSet<>()
                : newTrainersList.stream()
                .map(trainer -> trainerRepository.findByUsername(trainer)
                        .orElseThrow(() -> {
                            log.info("Trainer not found for updating trainers: {}", trainer);
                            return new TrainerNotFoundException(
                                    String.format("Trainer not found for updating trainers: %s", trainer));
                        }))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        traineeEntity.getTrainers().clear();
        traineeEntity.getTrainers().addAll(newSetOfTrainers);

        traineeRepository.save(traineeEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> findNotAssignedTrainersToTrainee(String traineeUsername) {
        return trainerRepository.findNotAssignedToTrainee(traineeUsername)
                .stream()
                .map(mappers::mapTrainerEntityToTrainer)
                .toList();
    }
}
