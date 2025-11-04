package com.example.gymyou.service.impl;

import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.UserNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.User;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.UserRepository;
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
    private UserRepository userRepository;
    private UsernamePasswordService usernamePasswordService;

    @Override
    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        log.info("Creating trainee {} {}", firstName, lastName);
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(usernamePasswordService.generateUsername(firstName, lastName));
        user.setPassword(usernamePasswordService.generatePassword());
        user.setActive(true);
        User updatedUser = userRepository.save(user);
        Trainee trainee = new Trainee();
        trainee.setUserId(updatedUser.getId());
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        return traineeRepository.save(trainee);
    }

    @Override
    public Trainee update(String username, String firstName, String lastName,
                          LocalDate dateOfBirth, String address, Boolean isActive) {
        log.info("Updating trainee {} {}", firstName, lastName);
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            log.info("User not found for update: {} {}", firstName, lastName);
            throw new UserNotFoundException("User not found for update: " + firstName + lastName);
        }
        user.setActive(isActive);
        userRepository.update(user);
        Trainee trainee = traineeRepository.findByUserId(user.getId()).orElse(null);
        if (trainee == null) {
            log.info("Trainee not found for update: {} {}", firstName, lastName);
            throw new TraineeNotFoundException("Trainee not found for update: " + firstName + lastName);
        }
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setAddress(address);
        return traineeRepository.update(trainee);
    }


    @Override
    public Trainee select(String username) {
        log.info("Selecting trainee {}", username);
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            log.info("User not found for select: {}", username);
            throw new UserNotFoundException("User not found for select: " + username);
        }
        Trainee trainee = traineeRepository.findByUserId(user.getId()).orElse(null);
        if (trainee == null) {
            log.info("Trainee not found for select: {}", username);
            throw new TraineeNotFoundException("Trainee not found for select: " + username);
        }
        return trainee;
    }

    @Override
    public void delete(String username) {
        log.info("Deleting trainee {}", username);
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            log.info("User not found for delete: {}", username);
            throw new UserNotFoundException("User not found for delete: " + username);
        }
        Trainee trainee = traineeRepository.findByUserId(user.getId()).orElse(null);
        if (trainee == null) {
            log.info("Trainee not found for delete: {}", username);
            throw new TraineeNotFoundException("Trainee not found for delete: " + username);
        }
        traineeRepository.deleteById(trainee.getId());
    }
}
