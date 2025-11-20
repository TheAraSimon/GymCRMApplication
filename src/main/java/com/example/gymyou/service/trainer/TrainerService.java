package com.example.gymyou.service.trainer;

import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;

public interface TrainerService {
    Trainer create(String firstName, String lastName, TrainingTypeName specialization);

    Trainer selectTrainerByUsername(String username, String password);

    Trainer update(String username, String password,
                   TrainingTypeName specialization, Boolean isActive);

    void changePassword(String username, String oldPassword);

    void activate(String username, String password);

    void deactivate(String username, String password);
}
