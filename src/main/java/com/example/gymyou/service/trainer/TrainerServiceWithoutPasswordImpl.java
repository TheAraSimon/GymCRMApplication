package com.example.gymyou.service.trainer;

import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.service.mappers.TrainerEntityToTrainerMapper;
import com.example.gymyou.service.users.UsernamePasswordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrainerServiceWithoutPasswordImpl implements TrainerServiceWithoutPassword {

    private final TrainerRepository trainerRepository;
    private final UsernamePasswordService usernamePasswordService;
    private final TrainerEntityToTrainerMapper trainerEntityToTrainerMapper;

    @Override
    @Transactional
    public Trainer create(String firstName, String lastName, TrainingTypeName specialization) {
        log.info("Creating trainer {} {}", firstName, lastName);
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
        log.info("Selecting trainer by username {}", username);
        TrainerEntity trainerEntity = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainer not found for selectByUsername: {}", username);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for selectByUsername: %s", username));
                });
        return trainerEntityToTrainerMapper.mapTrainerEntityToTrainer(trainerEntity);
    }

    @Override
    @Transactional
    public Trainer update(String username, TrainingTypeName specialization, Boolean isActive) {
        log.info("Updating trainer by username {}", username);

        TrainerEntity trainerEntity = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainer not found for update: {}", username);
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
    public void changePassword(String username) {
        log.info("Changing password of username {}", username);

        TrainerEntity trainerEntity = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainer not found for changing password: {}", username);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for changing password: %s", username));
                });

        String newPassword = usernamePasswordService.generatePassword();
        trainerEntity.setPassword(newPassword);
        trainerRepository.save(trainerEntity);
    }

    @Override
    @Transactional
    public void activate(String username) {
        log.info("Activating trainer by username {}", username);
        TrainerEntity trainerEntity = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainer not found for activating: {}", username);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for activating: %s", username));
                });

        if (trainerEntity.isActive()) {
            log.info("Trainer {} is already active", username);
            throw new IllegalStateException(String.format("Trainer %s is already active", username));
        }

        trainerEntity.setActive(true);
        trainerRepository.save(trainerEntity);
    }

    @Override
    @Transactional
    public void deactivate(String username) {
        log.info("Deactivating trainer by username {}", username);

        TrainerEntity trainerEntity = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainer not found for deactivating: {}", username);
                    return new TrainerNotFoundException(
                            String.format("Trainer not found for deactivating: %s", username));
                });

        if (!trainerEntity.isActive()) {
            log.info("Trainer {} is already inactive", username);
            throw new IllegalStateException(String.format("Trainer %s is already inactive", username));
        }

        trainerEntity.setActive(false);
        trainerRepository.save(trainerEntity);
    }
}
