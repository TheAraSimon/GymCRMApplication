package com.example.gymyou.service.trainee;

import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;

import java.time.LocalDate;
import java.util.List;

public interface TraineeService {
    Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address);

    Trainee selectTraineeByUsername(String username, String password);

    Trainee update(String username, String password,
                   LocalDate dateOfBirth, String address, Boolean isActive);

    void changePassword(String username, String oldPassword);

    void activate(String username, String password);

    void deactivate(String username, String password);

    void deleteByUsername(String username, String password);

    void updateTrainersOfTrainee(String traineeUsername, String password, List<String> trainerUsernames);

    List<Trainer> findNotAssignedTrainersToTrainee(String traineeUsername, String traineePassword);

}