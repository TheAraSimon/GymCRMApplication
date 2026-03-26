package com.example.gymyou.integration.stepdefs;

import com.example.gymyou.integration.context.ScenarioContext;
import com.example.gymyou.integration.helper.GymyouTestDataHelper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.junit.jupiter.api.Assertions;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

public class GymyouCommonSteps extends AbstractGymyouIntegrationSteps {

    private final GymyouTestDataHelper gymyouTestDataHelper;

    public GymyouCommonSteps(
            TestRestTemplate restTemplate,
            ScenarioContext scenarioContext,
            GymyouTestDataHelper gymyouTestDataHelper
    ) {
        super(restTemplate, scenarioContext);
        this.gymyouTestDataHelper = gymyouTestDataHelper;
    }

    @Given("an authenticated user {string}")
    public void anAuthenticatedUser(String username) {
        authenticateUser(username, "testPass123");
    }

    @Given("an authenticated user {string} with password {string}")
    public void anAuthenticatedUserWithPassword(String username, String password) {
        authenticateUser(username, password);
    }

    @Given("the user {string} is authenticated with password {string}")
    public void theUserIsAuthenticatedWithPassword(String username, String password) {
        authenticateUser(username, password);
    }

    @Given("an inactive user exists with username {string} and password {string}")
    public void anInactiveUserExistsWithUsernameAndPassword(String username, String password) {
        gymyouTestDataHelper.ensureUserExistsWithPassword(
                username,
                password,
                gymyouTestDataHelper.extractFirstName(username),
                gymyouTestDataHelper.extractLastName(username),
                false
        );
    }

    private void authenticateUser(String username, String password) {
        gymyouTestDataHelper.ensureUserPassword(username, password);

        HttpHeaders loginHeaders = new HttpHeaders();
        loginHeaders.setContentType(MediaType.APPLICATION_JSON);

        String loginBody = """
                {
                  "username": "%s",
                  "password": "%s"
                }
                """.formatted(username, password);

        ResponseEntity<String> loginResponse = restTemplate.exchange(
                buildUrl("/api/login"),
                HttpMethod.POST,
                new HttpEntity<>(loginBody, loginHeaders),
                String.class
        );

        Assertions.assertEquals(
                HttpStatus.OK,
                loginResponse.getStatusCode(),
                String.format("Expected login to succeed for username %s", username)
        );

        String authorization = loginResponse.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        Assertions.assertNotNull(authorization, "Authorization header must be present after login");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        scenarioContext.setHeaders(headers);
        scenarioContext.setAuthenticatedUsername(username);
        scenarioContext.setAuthenticatedPassword(password);
    }

    @Given("no authentication token")
    public void noAuthenticationToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        scenarioContext.setHeaders(headers);
    }

    @Then("the response status should be 200")
    public void theResponseStatusShouldBe200() {
        Assertions.assertEquals(HttpStatus.OK, scenarioContext.getResponse().getStatusCode());
    }

    @Then("the response status should be 400")
    public void theResponseStatusShouldBe400() {
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, scenarioContext.getResponse().getStatusCode());
    }

    @Then("the response status should be 401")
    public void theResponseStatusShouldBe401() {
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, scenarioContext.getResponse().getStatusCode());
    }

    @Then("the response status should be 404")
    public void theResponseStatusShouldBe404() {
        Assertions.assertEquals(HttpStatus.NOT_FOUND, scenarioContext.getResponse().getStatusCode());
    }

    @Then("the response status should be 500")
    public void theResponseStatusShouldBe500() {
        Assertions.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, scenarioContext.getResponse().getStatusCode());
    }
}