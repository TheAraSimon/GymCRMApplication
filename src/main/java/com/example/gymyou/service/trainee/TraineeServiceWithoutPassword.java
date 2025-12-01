package com.example.gymyou.service.trainee;

import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface TraineeServiceWithoutPassword {
    Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address);

    Trainee getTraineeByUsername(String username);

    Set<Trainer> getTraineesTrainersList(String username);

    Trainee update(String username, LocalDate dateOfBirth, String address, Boolean isActive);

    void changePassword(String username, String newPassword);

    void activate(String username);

    void deactivate(String username);

    void deleteByUsername(String username);

    void updateTrainersOfTrainee(String traineeUsername, List<String> trainerUsernames);

    List<Trainer> findNotAssignedTrainersToTrainee(String traineeUsername);
}
