package com.example.gymyou.service.trainer;

import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;

import java.util.Set;

public interface TrainerService {
    Trainer create(String firstName, String lastName, TrainingTypeName specialization);

    Trainer getTrainerByUsername(String username, String password);

    Set<Trainee> getTrainersTraineesList(String username, String password);

    Trainer update(String username, String password,
                   TrainingTypeName specialization, Boolean isActive);

    void changePassword(String username, String oldPassword, String newPassword);

    void activate(String username, String password);

    void deactivate(String username, String password);
}
