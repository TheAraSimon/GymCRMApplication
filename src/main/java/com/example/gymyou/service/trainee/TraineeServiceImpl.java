package com.example.gymyou.service.trainee;

import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.service.auth.UserAuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class TraineeServiceImpl implements TraineeService {

    private final TraineeServiceWithoutPassword traineeServiceWithoutPassword;
    private final UserAuthenticationService userAuthenticationService;

    @Override
    @Transactional
    public Trainee create(String firstName, String lastName, LocalDate dateOfBirth, String address) {
        return traineeServiceWithoutPassword.create(firstName, lastName, dateOfBirth, address);
    }

    @Override
    @Transactional(readOnly = true)
    public Trainee getTraineeByUsername(String username, String password) {
        userAuthenticationService.authenticateTrainee(username, password);
        return traineeServiceWithoutPassword.getTraineeByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Trainer> getTraineesTrainersList(String username, String password) {
        userAuthenticationService.authenticateTrainee(username, password);
        return traineeServiceWithoutPassword.getTraineesTrainersList(username);
    }

    @Override
    @Transactional
    public Trainee update(String username, String password,
                          LocalDate dateOfBirth, String address, Boolean isActive) {
        userAuthenticationService.authenticateTrainee(username, password);
        return traineeServiceWithoutPassword.update(username, dateOfBirth, address, isActive);
    }

    @Override
    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) {
        userAuthenticationService.authenticateTrainee(username, oldPassword);
        traineeServiceWithoutPassword.changePassword(username, newPassword);
    }

    @Override
    @Transactional
    public void activate(String username, String password) {
        userAuthenticationService.authenticateTrainee(username, password);
        traineeServiceWithoutPassword.activate(username);
    }

    @Override
    @Transactional
    public void deactivate(String username, String password) {
        userAuthenticationService.authenticateTrainee(username, password);
        traineeServiceWithoutPassword.deactivate(username);
    }

    @Override
    @Transactional
    public void deleteByUsername(String username, String password) {
        userAuthenticationService.authenticateTrainee(username, password);
        traineeServiceWithoutPassword.deleteByUsername(username);
    }

    @Override
    @Transactional
    public void updateTrainersOfTrainee(String traineeUsername, String password, List<String> trainerUsernames) {
        userAuthenticationService.authenticateTrainee(traineeUsername, password);
        traineeServiceWithoutPassword.updateTrainersOfTrainee(traineeUsername, trainerUsernames);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> findNotAssignedTrainersToTrainee(String traineeUsername, String traineePassword) {
        userAuthenticationService.authenticateTrainee(traineeUsername, traineePassword);
        return traineeServiceWithoutPassword.findNotAssignedTrainersToTrainee(traineeUsername);
    }
}
