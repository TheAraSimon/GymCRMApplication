package com.example.gymyou.service;

import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;

public interface TrainerService {
    Trainer create(String firstName, String lastName, TrainingTypeName specialization);

    Trainer update(String username, String firstName, String lastName,
                   TrainingTypeName specialization, Boolean isActive);

    Trainer selectTrainerByUsername(String username);
}
