package com.example.gymyou.service;

import com.example.gymyou.model.Trainee;

import java.time.LocalDate;

public interface TraineeService {

    Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address);

    Trainee update(String username, String firstName, String lastName,
                   LocalDate dateOfBirth, String address, Boolean isActive);

    Trainee select(String username);

    void delete(String username);

}
