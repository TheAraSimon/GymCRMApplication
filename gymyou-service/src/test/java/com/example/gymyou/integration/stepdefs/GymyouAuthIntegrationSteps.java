package com.example.gymyou.integration.stepdefs;

import com.example.gymyou.integration.context.ScenarioContext;
import com.example.gymyou.integration.helper.GymyouTestDataHelper;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.repository.TrainerRepository;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

public class GymyouAuthIntegrationSteps extends AbstractGymyouIntegrationSteps {

    private final TrainerRepository trainerRepository;
    private final PasswordEncoder passwordEncoder;
    private final GymyouTestDataHelper gymyouTestDataHelper;

    public GymyouAuthIntegrationSteps(
            TestRestTemplate restTemplate,
            ScenarioContext scenarioContext,
            TrainerRepository trainerRepository,
            PasswordEncoder passwordEncoder,
            GymyouTestDataHelper gymyouTestDataHelper
    ) {
        super(restTemplate, scenarioContext);
        this.trainerRepository = trainerRepository;
        this.passwordEncoder = passwordEncoder;
        this.gymyouTestDataHelper = gymyouTestDataHelper;
    }

    @Given("a user exists with username {string} and password {string}")
    public void aUserExistsWithUsernameAndPassword(String username, String password) {
        gymyouTestDataHelper.ensureUserExistsWithPassword(
                username,
                password,
                "Ara",
                "Simon",
                true
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        scenarioContext.setHeaders(headers);
    }

    @When("the client sends a valid login request with username {string} and password {string}")
    public void theClientSendsAValidLoginRequestWithUsernameAndPassword(String username, String password) {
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

    @And("the user's password is updated in the database for username {string}")
    public void theUsersPasswordIsUpdatedInTheDatabaseForUsername(String username) {
        String newPassword = "newPass123";

        TrainerEntity trainer = trainerRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError(String.format("User not found: %s", username)));

        Assertions.assertTrue(
                passwordEncoder.matches(newPassword, trainer.getPassword()),
                "Expected password to be updated in database"
        );
    }
}