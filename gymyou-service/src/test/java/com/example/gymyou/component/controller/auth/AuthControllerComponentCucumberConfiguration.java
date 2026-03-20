package com.example.gymyou.component.controller.auth;

import com.example.gymyou.GymyouApplication;
import com.example.gymyou.security.BruteForceProtector;
import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
import com.example.gymyou.service.users.UserAuthenticationService;
import com.example.gymyou.service.users.UserService;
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
public class AuthControllerComponentCucumberConfiguration {

    @MockBean
    private UserAuthenticationService userAuthenticationService;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private GymyouUserDetailsService gymyouUserDetailsService;

    @MockBean
    private BruteForceProtector bruteForceProtector;
}