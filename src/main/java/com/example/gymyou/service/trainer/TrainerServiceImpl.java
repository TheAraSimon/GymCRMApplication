package com.example.gymyou.service.trainer;

import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;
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

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TrainerServiceImpl implements TrainerService {
    private final Counter trainerRegistrationCounter;
    private final TrainerRepository trainerRepository;
    private final UserService userService;
    private final TrainerEntityToTrainerMapper trainerEntityToTrainerMapper;
    private final TraineeEntityToTraineeMapper traineeEntityToTraineeMapper;
    private final PasswordEncoder passwordEncoder;

    public TrainerServiceImpl(
            @Qualifier("trainerRegistrationCounter") Counter trainerRegistrationCounter,
            TrainerRepository trainerRepository,
            UserService userService,
            TrainerEntityToTrainerMapper trainerEntityToTrainerMapper,
            TraineeEntityToTraineeMapper traineeEntityToTraineeMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.trainerRegistrationCounter = trainerRegistrationCounter;
        this.trainerRepository = trainerRepository;
        this.userService = userService;
        this.trainerEntityToTrainerMapper = trainerEntityToTrainerMapper;
        this.traineeEntityToTraineeMapper = traineeEntityToTraineeMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Trainer create(String firstName, String lastName, TrainingTypeName specialization) {
        log.info("txId={} [TrainerService] Creating trainer {} {}",
                TransactionContext.getTransactionId(), firstName, lastName);
        TrainerEntity trainerEntity = new TrainerEntity();
        trainerEntity.setFirstName(firstName);
        trainerEntity.setLastName(lastName);
        trainerEntity.setUsername(userService.generateUsername(firstName, lastName));
        String rawPassword = userService.generatePassword();
        trainerEntity.setPassword(passwordEncoder.encode(rawPassword));
        trainerEntity.setActive(true);
        trainerEntity.setSpecialization(specialization);
        trainerRegistrationCounter.increment();
        TrainerEntity savedTrainerEntity = trainerRepository.save(trainerEntity);
        Trainer trainer = trainerEntityToTrainerMapper.mapTrainerEntityToTrainer(savedTrainerEntity);
        trainer.setPassword(rawPassword);
        return trainer;
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer getTrainerByUsername(String username) {
        log.info("txId={} [TrainerService] Selecting trainer by username {}",
                TransactionContext.getTransactionId(), username);
        TrainerEntity trainerEntity = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TrainerService] Trainer not found for selectByUsername: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for selectByUsername: %s", username));
                });
        return trainerEntityToTrainerMapper.mapTrainerEntityToTrainer(trainerEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Trainee> getTrainersTraineesList(String username) {
        log.info("txId={} [TrainerService] Getting list of trainees of trainer by username {}",
                TransactionContext.getTransactionId(), username);

        TrainerEntity trainerEntity = trainerRepository.findWithTraineesByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TrainerService] Trainer not found for getting trainees: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for getting trainees: %s", username));
                });

        return trainerEntity.getTrainees().stream()
                .map(traineeEntityToTraineeMapper::mapTraineeEntityToTrainee)
                .collect(Collectors.toSet());
    }

    @Override
    @Transactional
    public Trainer update(String username, TrainingTypeName specialization, Boolean isActive) {
        log.info("txId={} [TrainerService] Updating trainer by username {}",
                TransactionContext.getTransactionId(), username);

        TrainerEntity trainerEntity = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TrainerService] Trainer not found for update: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for update: %s", username));
                });

        Optional.ofNullable(isActive)
                .ifPresent(trainerEntity::setActive);
        Optional.ofNullable(specialization)
                .ifPresent(trainerEntity::setSpecialization);
        return trainerEntityToTrainerMapper.mapTrainerEntityToTrainer(trainerRepository.save(trainerEntity));
    }

    @Override
    @Transactional
    public void activate(String username) {
        log.info("txId={} [TrainerService] Activating trainer by username {}",
                TransactionContext.getTransactionId(), username);
        TrainerEntity trainerEntity = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TrainerService] Trainer not found for activating: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for activating: %s", username));
                });

        if (trainerEntity.isActive()) {
            log.info("txId={} [TrainerService] Trainer {} is already active",
                    TransactionContext.getTransactionId(), username);
            throw new IllegalStateException(String.format("Trainer %s is already active", username));
        }

        trainerEntity.setActive(true);
        trainerRepository.save(trainerEntity);
    }

    @Override
    @Transactional
    public void deactivate(String username) {
        log.info("txId={} [TrainerService] Deactivating trainer by username {}",
                TransactionContext.getTransactionId(), username);

        TrainerEntity trainerEntity = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TrainerService] Trainer not found for deactivating: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for deactivating: %s", username));
                });

        if (!trainerEntity.isActive()) {
            log.info("txId={} [TrainerService] Trainer {} is already inactive",
                    TransactionContext.getTransactionId(), username);
            throw new IllegalStateException(String.format("Trainer %s is already inactive", username));
        }

        trainerEntity.setActive(false);
        trainerRepository.save(trainerEntity);
    }
}
