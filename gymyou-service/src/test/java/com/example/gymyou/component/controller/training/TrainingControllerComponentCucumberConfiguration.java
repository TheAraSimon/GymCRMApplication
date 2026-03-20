package com.example.gymyou.component.controller.training;

import com.example.gymyou.client.trainerworkloadservice.TrainerWorkloadServiceClient;
import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
import com.example.gymyou.service.trainee.TraineeService;
import com.example.gymyou.service.trainer.TrainerService;
import com.example.gymyou.service.training.TrainingService;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

@CucumberContextConfiguration
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TrainingControllerComponentCucumberConfiguration {

    @MockBean
    private TrainingService trainingService;

    @MockBean
    private TrainerService trainerService;

    @MockBean
    private TraineeService traineeService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private GymyouUserDetailsService gymyouUserDetailsService;

    @MockBean
    private TrainerWorkloadServiceClient trainerWorkloadServiceClient;
}