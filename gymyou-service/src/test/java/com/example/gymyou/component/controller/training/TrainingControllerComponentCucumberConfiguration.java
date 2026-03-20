package com.example.gymyou.component.controller.training;

import com.example.gymyou.GymyouApplication;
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
@SpringBootTest(
        classes = GymyouApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "eureka.client.enabled=false",
                "eureka.client.register-with-eureka=false",
                "eureka.client.fetch-registry=false",
                "spring.cloud.discovery.enabled=false"
        }
)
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