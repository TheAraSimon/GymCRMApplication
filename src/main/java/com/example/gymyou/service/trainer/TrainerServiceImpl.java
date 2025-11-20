package com.example.gymyou.service.trainer;

import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.UserAuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrainerServiceImpl implements TrainerService {

    private final TrainerServiceWithoutPassword trainerServiceWithoutPassword;
    private final UserAuthenticationService userAuthenticationService;

    @Override
    @Transactional
    public Trainer create(String firstName, String lastName, TrainingTypeName specialization) {
        return trainerServiceWithoutPassword.create(firstName, lastName, specialization);
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer selectTrainerByUsername(String username, String password) {
        userAuthenticationService.authenticateTrainer(username, password);
        return trainerServiceWithoutPassword.selectTrainerByUsername(username);
    }

    @Override
    @Transactional
    public Trainer update(String username, String password,
                          TrainingTypeName specialization, Boolean isActive) {
        userAuthenticationService.authenticateTrainer(username, password);
        return trainerServiceWithoutPassword.update(username, specialization, isActive);
    }

    @Override
    @Transactional
    public void changePassword(String username, String oldPassword) {
        userAuthenticationService.authenticateTrainer(username, oldPassword);
        trainerServiceWithoutPassword.changePassword(username);
    }

    @Override
    @Transactional
    public void activate(String username, String password) {
        userAuthenticationService.authenticateTrainer(username, password);
        trainerServiceWithoutPassword.activate(username);
    }

    @Override
    @Transactional
    public void deactivate(String username, String password) {
        userAuthenticationService.authenticateTrainer(username, password);
        trainerServiceWithoutPassword.deactivate(username);
    }
}
