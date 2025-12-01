package com.example.gymyou.service.trainee;

import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public interface TraineeService {
    Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address);

    Trainee getTraineeByUsername(String username, String password);

    Set<Trainer> getTraineesTrainersList(String username, String password);

    Trainee update(String username, String password,
                   LocalDate dateOfBirth, String address, Boolean isActive);

    void changePassword(String username, String oldPassword, String newPassword);

    void activate(String username, String password);

    void deactivate(String username, String password);

    void deleteByUsername(String username, String password);

    void updateTrainersOfTrainee(String traineeUsername, String password, List<String> trainerUsernames);

    List<Trainer> findNotAssignedTrainersToTrainee(String traineeUsername, String traineePassword);

}