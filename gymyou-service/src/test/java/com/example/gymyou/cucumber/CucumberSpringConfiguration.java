package com.example.gymyou.cucumber;

import com.example.gymyou.GymyouApplication;
import com.example.gymyou.client.messaging.WorkloadEventPublisher;
import com.example.gymyou.client.trainerworkloadservice.TrainerWorkloadServiceClientAdapter;
import com.example.gymyou.security.BruteForceProtector;
import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.AuthenticationManager;

@CucumberContextConfiguration
@SpringBootTest(
        classes = GymyouApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "eureka.client.enabled=false",
                "eureka.client.register-with-eureka=false",
                "eureka.client.fetch-registry=false"
        }
)
public class CucumberSpringConfiguration {

    @MockBean
    private JwtService jwtService;

    @MockBean
    private GymyouUserDetailsService userDetailsService;

    @MockBean
    private WorkloadEventPublisher workloadEventPublisher;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private BruteForceProtector bruteForceProtector;

    @MockBean
    private TrainerWorkloadServiceClientAdapter trainerWorkloadServiceClientAdapter;
}