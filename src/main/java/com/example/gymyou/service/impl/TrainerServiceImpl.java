package com.example.gymyou.service.impl;

import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.exception.TrainingTypeNotFoundException;
import com.example.gymyou.exception.UserNotFoundException;
import com.example.gymyou.model.*;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.TrainingTypeRepository;
import com.example.gymyou.repository.UserRepository;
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
    private UserRepository userRepository;
    private TrainingTypeRepository trainingTypeRepository;
    private UsernamePasswordService usernamePasswordService;
    @Override
    public Trainer create(String firstName, String lastName, TrainingTypeName specialization) {
        log.info("Creating trainer {} {}", firstName, lastName);
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(usernamePasswordService.generateUsername(firstName, lastName));
        user.setPassword(usernamePasswordService.generatePassword());
        user.setActive(true);
        User updatedUser = userRepository.save(user);
        Trainer trainer = new Trainer();
        trainer.setUserId(updatedUser.getId());
        TrainingType trainingTypeToSet = trainingTypeRepository.findByName(specialization).orElseThrow(() -> {
            log.info("Specialization not found for creating trainer: {}", specialization);
            return new TrainingTypeNotFoundException("Specialization not found for creating trainer: " + specialization);
        });
        trainer.setSpecializationTypeId(trainingTypeToSet.getId());
        return trainerRepository.save(trainer);
    }

    @Override
    public Trainer update(String username, String firstName, String lastName,
                          TrainingTypeName specialization, Boolean isActive) {
        log.info("Updating trainer {} {}", firstName, lastName);
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            log.info("User not found for update: {} {}", firstName, lastName);
            throw new UserNotFoundException("User not found for update: " + firstName + lastName);
        }
        user.setActive(isActive);
        userRepository.update(user);
        Trainer trainer = trainerRepository.findByUserId(user.getId()).orElse(null);
        if (trainer == null) {
            log.info("Trainer not found for update: {} {}", firstName, lastName);
            throw new TrainerNotFoundException("Trainer not found for update: " + firstName + lastName);
        }

        TrainingType trainingTypeToSet = trainingTypeRepository.findByName(specialization).orElseThrow(() -> {
            log.info("Specialization not found for updating trainer: {}", specialization);
            return new TrainingTypeNotFoundException("Specialization not found for updating trainer: " + specialization);
        });
        trainer.setSpecializationTypeId(trainingTypeToSet.getId());
        return trainerRepository.update(trainer);
    }

    @Override
    public Trainer select(String username) {
        log.info("Selecting trainer {}", username);
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            log.info("User not found for select: {}", username);
            throw new UserNotFoundException("User not found for select: " + username);
        }
        Trainer trainer = trainerRepository.findByUserId(user.getId()).orElse(null);
        if (trainer == null) {
            log.info("Trainer not found for select: {}", username);
            throw new TrainerNotFoundException("Trainer not found for select: " + username);
        }
        return trainer;
    }
}
