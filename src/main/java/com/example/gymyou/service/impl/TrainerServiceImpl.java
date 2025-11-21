package com.example.gymyou.service.impl;

import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.*;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.service.TrainerService;
import com.example.gymyou.util.UsernamePasswordService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@AllArgsConstructor
public class TrainerServiceImpl implements TrainerService {

    private TrainerRepository trainerRepository;
    private UsernamePasswordService usernamePasswordService;

    @Override
    public Trainer create(String firstName, String lastName, TrainingTypeName specialization) {
        log.info("Creating trainer {} {}", firstName, lastName);
        Trainer trainer = new Trainer();
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setUsername(usernamePasswordService.generateUsername(firstName, lastName));
        trainer.setPassword(usernamePasswordService.generatePassword());
        trainer.setActive(true);
        trainer.setSpecialization(specialization);
        return trainerRepository.save(trainer);
    }

    @Override
    public Trainer update(String username, String firstName, String lastName,
                          TrainingTypeName specialization, Boolean isActive) {
        log.info("Updating trainer {} {}", firstName, lastName);
        Trainer trainer = trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainer not found for update: {}", username);
                    return new TrainerNotFoundException(String.format("Trainer not found for update: %s", username));
                });
        trainer.setActive(isActive);
        trainer.setSpecialization(specialization);
        return trainerRepository.update(trainer);
    }

    @Override
    public Trainer selectTrainerByUsername(String username) {
        log.info("Selecting trainer {}", username);
        return trainerRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainer not found for select: {}", username);
                    return new TrainerNotFoundException(String.format("Trainer not found for select: %s", username));
                });
    }
}
