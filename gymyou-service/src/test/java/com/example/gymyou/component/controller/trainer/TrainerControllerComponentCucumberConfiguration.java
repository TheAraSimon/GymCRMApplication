package com.example.gymyou.component.controller.trainer;

import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
import com.example.gymyou.service.trainer.TrainerService;
import com.example.gymyou.service.training.TrainingService;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

@CucumberContextConfiguration
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TrainerControllerComponentCucumberConfiguration {

    @MockBean
    private TrainerService trainerService;

    @MockBean
    private TrainingService trainingService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private GymyouUserDetailsService gymyouUserDetailsService;
}
