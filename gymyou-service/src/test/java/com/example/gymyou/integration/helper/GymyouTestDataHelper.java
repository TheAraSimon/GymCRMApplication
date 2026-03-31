package com.example.gymyou.integration.helper;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GymyouTestDataHelper {

    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public TraineeEntity ensureTraineeExists(String username, String firstName, String lastName, boolean active) {
        return traineeRepository.findByUsername(username)
                .map(existing -> {
                    existing.setFirstName(capitalize(firstName));
                    existing.setLastName(capitalize(lastName));
                    existing.setActive(active);
                    return traineeRepository.save(existing);
                })
                .orElseGet(() -> {
                    TraineeEntity trainee = new TraineeEntity();
                    trainee.setUsername(username);
                    trainee.setFirstName(capitalize(firstName));
                    trainee.setLastName(capitalize(lastName));
                    trainee.setPassword(passwordEncoder.encode("testPass123"));
                    trainee.setActive(active);
                    return traineeRepository.save(trainee);
                });
    }

    public TrainerEntity ensureTrainerExists(
            String username,
            String firstName,
            String lastName,
            TrainingTypeName specialization,
            boolean active
    ) {
        return trainerRepository.findByUsername(username)
                .map(existing -> {
                    existing.setFirstName(capitalize(firstName));
                    existing.setLastName(capitalize(lastName));
                    existing.setActive(active);
                    existing.setSpecialization(specialization);
                    return trainerRepository.save(existing);
                })
                .orElseGet(() -> {
                    TrainerEntity trainer = new TrainerEntity();
                    trainer.setUsername(username);
                    trainer.setFirstName(capitalize(firstName));
                    trainer.setLastName(capitalize(lastName));
                    trainer.setPassword(passwordEncoder.encode("testPass123"));
                    trainer.setSpecialization(specialization);
                    trainer.setActive(active);
                    return trainerRepository.save(trainer);
                });
    }

    public void ensureUserExistsWithPassword(
            String username,
            String rawPassword,
            String firstName,
            String lastName,
            boolean active
    ) {
        trainerRepository.findByUsername(username)
                .map(existing -> {
                    existing.setFirstName(capitalize(firstName));
                    existing.setLastName(capitalize(lastName));
                    existing.setPassword(passwordEncoder.encode(rawPassword));
                    existing.setActive(active);
                    return trainerRepository.save(existing);
                })
                .orElseGet(() -> {
                    TrainerEntity trainer = new TrainerEntity();
                    trainer.setUsername(username);
                    trainer.setFirstName(capitalize(firstName));
                    trainer.setLastName(capitalize(lastName));
                    trainer.setPassword(passwordEncoder.encode(rawPassword));
                    trainer.setActive(active);
                    return trainerRepository.save(trainer);
                });
    }

    public void ensureUserPassword(String username, String rawPassword) {
        userRepository.findByUsername(username)
                .map(existing -> {
                    existing.setPassword(passwordEncoder.encode(rawPassword));
                    return userRepository.save(existing);
                })
                .orElseGet(() -> {
                    TrainerEntity trainer = new TrainerEntity();
                    trainer.setUsername(username);
                    trainer.setFirstName(capitalize(extractFirstName(username)));
                    trainer.setLastName(capitalize(extractLastName(username)));
                    trainer.setPassword(passwordEncoder.encode(rawPassword));
                    trainer.setSpecialization(TrainingTypeName.FITNESS);
                    trainer.setActive(true);
                    return userRepository.save(trainer);
                });
    }

    public TraineeEntity ensureTraineeExists(String username, boolean active) {
        return ensureTraineeExists(
                username,
                extractFirstName(username),
                extractLastName(username),
                active
        );
    }

    public TrainerEntity ensureFitnessTrainerExists(String username, boolean active) {
        return ensureTrainerExists(
                username,
                extractFirstName(username),
                extractLastName(username),
                TrainingTypeName.FITNESS,
                active
        );
    }

    public String extractFirstName(String username) {
        if (username == null || username.isBlank()) {
            return "Unknown";
        }
        int dot = username.indexOf('.');
        return dot > 0 ? username.substring(0, dot) : username;
    }

    public String extractLastName(String username) {
        if (username == null || username.isBlank()) {
            return "User";
        }
        int dot = username.indexOf('.');
        if (dot > 0 && dot < username.length() - 1) {
            String lastName = username.substring(dot + 1);
            return lastName.replaceAll("\\d+$", "");
        }
        return "User";
    }

    public String capitalize(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        return String.format("%s%s", Character.toUpperCase(value.charAt(0)), value.substring(1).toLowerCase());
    }
}