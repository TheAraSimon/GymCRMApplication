package com.example.gymyou.service.trainee;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.service.mappers.trainee.TraineeEntityToTraineeMapper;
import com.example.gymyou.service.mappers.trainer.TrainerEntityToTrainerMapper;
import com.example.gymyou.service.users.UserService;
import io.micrometer.core.instrument.Counter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TraineeServiceImpl implements TraineeService {
    private final Counter traineeRegistrationCounter;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final UserService userService;
    private final TraineeEntityToTraineeMapper traineeEntityToTraineeMapper;
    private final TrainerEntityToTrainerMapper trainerEntityToTrainerMapper;
    private final PasswordEncoder passwordEncoder;

    public TraineeServiceImpl(
            @Qualifier("traineeRegistrationCounter") Counter traineeRegistrationCounter,
            TraineeRepository traineeRepository,
            TrainerRepository trainerRepository,
            UserService userService,
            TraineeEntityToTraineeMapper traineeEntityToTraineeMapper,
            TrainerEntityToTrainerMapper trainerEntityToTrainerMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.traineeRegistrationCounter = traineeRegistrationCounter;
        this.traineeRepository = traineeRepository;
        this.trainerRepository = trainerRepository;
        this.userService = userService;
        this.traineeEntityToTraineeMapper = traineeEntityToTraineeMapper;
        this.trainerEntityToTrainerMapper = trainerEntityToTrainerMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        log.info("txId={} [TraineeService] Creating trainee {} {}",
                TransactionContext.getTransactionId(), firstName, lastName);
        TraineeEntity traineeEntity = new TraineeEntity();
        traineeEntity.setFirstName(firstName);
        traineeEntity.setLastName(lastName);
        traineeEntity.setUsername(userService.generateUsername(firstName, lastName));
        String rawPassword = userService.generatePassword();
        traineeEntity.setPassword(passwordEncoder.encode(rawPassword));
        traineeEntity.setActive(true);
        traineeEntity.setDateOfBirth(dateOfBirth);
        traineeEntity.setAddress(address);
        traineeRegistrationCounter.increment();
        TraineeEntity savedTraineeEntity = traineeRepository.save(traineeEntity);
        Trainee trainee = traineeEntityToTraineeMapper.mapTraineeEntityToTrainee(savedTraineeEntity);
        trainee.setPassword(rawPassword);
        return trainee;
    }

    @Override
    @Transactional(readOnly = true)
    public Trainee getTraineeByUsername(String username) {
        log.info("txId={} [TraineeService] Getting trainee by username {}",
                TransactionContext.getTransactionId(), username);
        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TraineeService] Trainee not found for selectByUsername: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for selectByUsername: %s", username));
                });
        return traineeEntityToTraineeMapper.mapTraineeEntityToTrainee(traineeEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Trainer> getTraineesTrainersList(String username) {
        log.info("txId={} [TraineeService] Getting list of trainers of trainee by username {}",
                TransactionContext.getTransactionId(), username);

        TraineeEntity traineeEntity = traineeRepository.findWithTrainersByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TraineeService] Trainee not found for getting trainers: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for getting trainers: %s", username));
                });

        return traineeEntity.getTrainers().stream()
                .map(trainerEntityToTrainerMapper::mapTrainerEntityToTrainer)
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public Trainee update(String username, LocalDate dateOfBirth, String address, Boolean isActive) {
        log.info("txId={} [TraineeService] Updating trainee by username {}",
                TransactionContext.getTransactionId(), username);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TraineeService] Trainee not found for update: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for update: %s", username));
                });

        Optional.ofNullable(isActive)
                .ifPresent(traineeEntity::setActive);
        Optional.ofNullable(dateOfBirth)
                .ifPresent(traineeEntity::setDateOfBirth);
        Optional.ofNullable(address)
                .ifPresent(traineeEntity::setAddress);
        return traineeEntityToTraineeMapper.mapTraineeEntityToTrainee(traineeRepository.save(traineeEntity));
    }

    @Override
    @Transactional
    public void activate(String username) {
        log.info("txId={} [TraineeService] Activating trainee by username {}",
                TransactionContext.getTransactionId(), username);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TraineeService] Trainee not found for activating: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for activating: %s", username));
                });

        if (traineeEntity.isActive()) {
            log.info("txId={} [TraineeService] Trainee {} is already active",
                    TransactionContext.getTransactionId(), username);
            throw new IllegalStateException(String.format("Trainee %s is already active", username));
        }

        traineeEntity.setActive(true);
        traineeRepository.save(traineeEntity);
    }

    @Override
    @Transactional
    public void deactivate(String username) {
        log.info("txId={} [TraineeService] Deactivating trainee by username {}",
                TransactionContext.getTransactionId(), username);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TraineeService] Trainee not found for deactivating: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for deactivating: %s", username));
                });

        if (!traineeEntity.isActive()) {
            log.info("txId={} [TraineeService] Trainee {} is already inactive",
                    TransactionContext.getTransactionId(), username);
            throw new IllegalStateException(String.format("Trainee %s is already inactive", username));
        }

        traineeEntity.setActive(false);
        traineeRepository.save(traineeEntity);
    }

    @Override
    @Transactional
    public void deleteByUsername(String username) {
        log.info("txId={} [TraineeService] Deleting trainee by username {}",
                TransactionContext.getTransactionId(), username);

        TraineeEntity traineeEntity = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TraineeService] Trainee not found for deleting: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for deleting: %s", username));
                });

        traineeRepository.delete(traineeEntity);
    }

    @Override
    @Transactional
    public void updateTrainersOfTrainee(String traineeUsername, List<String> newTrainersList) {
        log.info("txId={} [TraineeService] Updating list of trainers of trainee by username {}",
                TransactionContext.getTransactionId(), traineeUsername);

        TraineeEntity traineeEntity = traineeRepository.findWithTrainersByUsername(traineeUsername)
                .orElseThrow(() -> {
                    log.info("txId={} [TraineeService] Trainee not found for updating trainers: {}",
                            TransactionContext.getTransactionId(), traineeUsername);
                    return new TraineeNotFoundException(
                            String.format("Trainee not found for updating trainers: %s", traineeUsername));
                });

        Set<TrainerEntity> newSetOfTrainers = (newTrainersList == null || newTrainersList.isEmpty())
                ? new LinkedHashSet<>()
                : newTrainersList.stream()
                .map(trainer -> trainerRepository.findByUsername(trainer)
                        .orElseThrow(() -> {
                            log.info("txId={} [TraineeService] Trainer not found for updating trainers: {}",
                                    TransactionContext.getTransactionId(), trainer);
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
        log.info("txId={} [TraineeService] Find not assigned trainers to trainee. Trainee username: {}",
                TransactionContext.getTransactionId(), traineeUsername);
        return trainerRepository.findNotAssignedToTrainee(traineeUsername)
                .stream()
                .map(trainerEntityToTrainerMapper::mapTrainerEntityToTrainer)
                .toList();
    }
}
