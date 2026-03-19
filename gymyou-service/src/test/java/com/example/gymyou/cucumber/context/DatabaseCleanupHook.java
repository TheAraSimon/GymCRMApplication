package com.example.gymyou.cucumber.context;

import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.TrainingRepository;
import com.example.gymyou.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import io.cucumber.java.Before;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class DatabaseCleanupHook {

    @Autowired
    private TrainingRepository trainingRepository;
    @Autowired
    private TraineeRepository traineeRepository;
    @Autowired
    private TrainerRepository trainerRepository;
    @Autowired
    private UserRepository userRepository;

    @Before
    public void cleanDatabase() {
        trainingRepository.deleteAll();
        traineeRepository.deleteAll();
        trainerRepository.deleteAll();
        userRepository.deleteAll();
    }
}
