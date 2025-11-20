package com.example.gymyou.service.trainer;

import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;

public interface TrainerServiceWithoutPassword {
    Trainer create(String firstName, String lastName, TrainingTypeName specialization);

    Trainer selectTrainerByUsername(String username);

    Trainer update(String username, TrainingTypeName specialization, Boolean isActive);

    void changePassword(String username);

    void activate(String username);

    void deactivate(String username);
}
