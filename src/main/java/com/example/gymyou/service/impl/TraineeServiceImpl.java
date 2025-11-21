package com.example.gymyou.service.impl;

import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.service.TraineeService;
import com.example.gymyou.util.UsernamePasswordService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@Slf4j
@AllArgsConstructor
public class TraineeServiceImpl implements TraineeService {

    private TraineeRepository traineeRepository;
    private UsernamePasswordService usernamePasswordService;

    @Override
    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        log.info("Creating trainee {} {}", firstName, lastName);
        Trainee trainee = new Trainee();
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setUsername(usernamePasswordService.generateUsername(firstName, lastName));
        trainee.setPassword(usernamePasswordService.generatePassword());
        trainee.setActive(true);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        return traineeRepository.save(trainee);
    }

    @Override
    public Trainee update(String username, String firstName, String lastName,
                          LocalDate dateOfBirth, String address, Boolean isActive) {
        log.info("Updating trainee {} {}", firstName, lastName);
        Trainee trainee = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainee not found for update: {}", username);
                    return new TraineeNotFoundException(String.format("Trainee not found for update: %s", username));
                });
        trainee.setActive(isActive);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        return traineeRepository.update(trainee);
    }


    @Override
    public Trainee selectTraineeByUsername(String username) {
        log.info("Selecting trainee {}", username);
        return traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainee not found for select: {}", username);
                    return new TraineeNotFoundException(String.format("Trainee not found for select: %s", username));
                });
    }

    @Override
    public void deleteTraineeByUsername(String username) {
        log.info("Deleting trainee {}", username);
        Trainee trainee = traineeRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("Trainee not found for delete: {}", username);
                    return new TraineeNotFoundException(String.format("Trainee not found for delete: %s", username));
                });
        traineeRepository.deleteById(trainee.getId());
    }
}
