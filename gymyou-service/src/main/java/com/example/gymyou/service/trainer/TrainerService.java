package com.example.gymyou.service.trainer;

import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.TrainingTypeName;

import java.util.Set;

public interface TrainerService {
    Trainer create(String firstName, String lastName, TrainingTypeName specialization);

    Trainer getTrainerByUsername(String username);

    Set<Trainee> getTrainersTraineesList(String username);

    Trainer update(String username, TrainingTypeName specialization, Boolean isActive);

    void activate(String username);

    void deactivate(String username);
}
