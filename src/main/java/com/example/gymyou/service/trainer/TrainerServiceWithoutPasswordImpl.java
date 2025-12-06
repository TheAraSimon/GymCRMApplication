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
import com.example.gymyou.service.users.UsernamePasswordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrainerServiceWithoutPasswordImpl implements TrainerServiceWithoutPassword {

    private final TrainerRepository trainerRepository;
    private final UsernamePasswordService usernamePasswordService;
    private final TrainerEntityToTrainerMapper trainerEntityToTrainerMapper;
    private final TraineeEntityToTraineeMapper traineeEntityToTraineeMapper;

    @Override
    @Transactional
    public Trainer create(String firstName, String lastName, TrainingTypeName specialization) {
        log.info("txId={} [TrainerService] Creating trainer {} {}",
                TransactionContext.getTransactionId(), firstName, lastName);
        TrainerEntity trainerEntity = new TrainerEntity();
        trainerEntity.setFirstName(firstName);
        trainerEntity.setLastName(lastName);
        trainerEntity.setUsername(usernamePasswordService.generateUsername(firstName, lastName));
        trainerEntity.setPassword(usernamePasswordService.generatePassword());
        trainerEntity.setActive(true);
        trainerEntity.setSpecialization(specialization);
        return trainerEntityToTrainerMapper.mapTrainerEntityToTrainer(trainerRepository.save(trainerEntity));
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
    public void changePassword(String username, String newPassword) {
        log.info("txId={} [TrainerService] Changing password of username {}",
                TransactionContext.getTransactionId(), username);

        TrainerEntity trainerEntity = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [TrainerService] Trainer not found for changing password: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for changing password: %s", username));
                });

        trainerEntity.setPassword(newPassword);
        trainerRepository.save(trainerEntity);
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
