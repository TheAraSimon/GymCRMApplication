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
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

public class GymyouAuthComponentSteps extends AbstractGymyouComponentSteps {
    private final TrainerRepository trainerRepository;
    private final PasswordEncoder passwordEncoder;
    @Mock
    private final AuthenticationManager authenticationManager;
    @Mock
    private final BruteForceProtector bruteForceProtector;
    @Mock
    private final JwtService jwtService;

    public GymyouAuthComponentSteps(
            TestRestTemplate restTemplate,
            ScenarioContext scenarioContext,
            TrainerRepository trainerRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            BruteForceProtector bruteForceProtector,
            JwtService jwtService
    ) {
        super(restTemplate, scenarioContext);
        this.trainerRepository = trainerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.bruteForceProtector = bruteForceProtector;
        this.jwtService = jwtService;
    }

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
                    .authenticate(ArgumentMatchers.any());
        } else {
            when(jwtService.generateToken(username)).thenReturn("generated-jwt-token");
        }

        String body = """
                {
                  "username": "%s",
                  "password": "%s"
                }
                """.formatted(username, password);

        sendPost("/api/login", body);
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

        sendPut("/api/change-password", body);
    }

    @And("the response should contain authorization header")
    public void theResponseShouldContainAuthorizationHeader() {
        String authorization = scenarioContext.getResponse().getHeaders().getFirst("Authorization");
        Assertions.assertNotNull(authorization);
        Assertions.assertTrue(authorization.startsWith("Bearer "));
    }
}