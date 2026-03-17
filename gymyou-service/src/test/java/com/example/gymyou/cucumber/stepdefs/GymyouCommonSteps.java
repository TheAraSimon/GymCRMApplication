package com.example.gymyou.cucumber.stepdefs;

import com.example.gymyou.cucumber.context.ScenarioContext;
import com.example.gymyou.cucumber.helper.GymyouTestDataHelper;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.when;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class GymyouCommonSteps {

    @Autowired
    private ScenarioContext scenarioContext;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private GymyouUserDetailsService userDetailsService;

    @Autowired
    private GymyouTestDataHelper gymyouTestDataHelper;

    @Given("an authenticated user {string}")
    public void anAuthenticatedUser(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth("test-token");
        scenarioContext.setHeaders(headers);

        UserDetails user = User.withUsername(username)
                .password("ignored")
                .authorities("ROLE_TRAINER")
                .build();

        when(jwtService.extractToken(any())).thenReturn("test-token");
        when(jwtService.extractUsername("test-token")).thenReturn(username);
        when(jwtService.isTokenValid(eq("test-token"), any(UserDetails.class))).thenReturn(true);
        when(userDetailsService.loadUserByUsername(username)).thenReturn(user);
    }

    @Given("no authentication token")
    public void noAuthenticationToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        scenarioContext.setHeaders(headers);
    }

    @Given("a trainee exists with username {string}")
    public void aTraineeExistsWithUsername(String username) {
        gymyouTestDataHelper.ensureTraineeExists(
                username,
                gymyouTestDataHelper.extractFirstName(username),
                gymyouTestDataHelper.extractLastName(username),
                true
        );
    }

    @Given("a trainer exists with username {string}")
    public void aTrainerExistsWithUsername(String username) {
        gymyouTestDataHelper.ensureTrainerExists(
                username,
                gymyouTestDataHelper.extractFirstName(username),
                gymyouTestDataHelper.extractLastName(username),
                TrainingTypeName.FITNESS,
                true
        );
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
}