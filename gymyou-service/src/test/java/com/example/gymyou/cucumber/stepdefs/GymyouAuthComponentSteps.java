package com.example.gymyou.cucumber.stepdefs;

import com.example.gymyou.cucumber.context.ScenarioContext;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.security.BruteForceProtector;
import com.example.gymyou.security.JwtService;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")

public class GymyouAuthComponentSteps {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private BruteForceProtector bruteForceProtector;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private ScenarioContext scenarioContext;

    @Given("a user exists with username {string} and password {string}")
    public void aUserExistsWithUsernameAndPassword(String username, String password) {
        Optional<TrainerEntity> existing = trainerRepository.findByUsername(username);
        if (existing.isEmpty()) {
            TrainerEntity trainer = new TrainerEntity();
            trainer.setFirstName("Ara");
            trainer.setLastName("Simon");
            trainer.setUsername(username);
            trainer.setPassword(passwordEncoder.encode(password));
            trainer.setActive(true);
            trainer.setSpecialization(TrainingTypeName.FITNESS);
            trainerRepository.save(trainer);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        scenarioContext.setHeaders(headers);
    }

    @When("the client sends a valid login request with username {string} and password {string}")
    public void theClientSendsAValidLoginRequestWithUsernameAndPassword(String username, String password) {
        when(bruteForceProtector.isLocked(username)).thenReturn(false);

        if ("wrongPass".equals(password)) {
            doThrow(new BadCredentialsException("Bad credentials"))
                    .when(authenticationManager)
                    .authenticate(any());
        } else {
            when(jwtService.generateToken(username)).thenReturn("generated-jwt-token");
        }

        String body = """
                {
                  "username": "%s",
                  "password": "%s"
                }
                """.formatted(username, password);

        HttpEntity<String> entity = new HttpEntity<>(body, scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/api/login",
                HttpMethod.POST,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    @When("the client sends a valid change password request for username {string} with old password {string} and new password {string}")
    public void theClientSendsAValidChangePasswordRequestForUsernameWithOldPasswordAndNewPassword(
            String username, String oldPassword, String newPassword
    ) {
        String body = """
                {
                  "username": "%s",
                  "oldPassword": "%s",
                  "newPassword": "%s"
                }
                """.formatted(username, oldPassword, newPassword);

        HttpEntity<String> entity = new HttpEntity<>(body, scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/api/change-password",
                HttpMethod.PUT,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    @And("the response should contain authorization header")
    public void theResponseShouldContainAuthorizationHeader() {
        String authorization = scenarioContext.getResponse().getHeaders().getFirst("Authorization");
        Assertions.assertNotNull(authorization);
        Assertions.assertTrue(authorization.startsWith("Bearer "));
    }
}