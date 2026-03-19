package com.example.gymyou.cucumber.stepdefs;

import com.example.gymyou.cucumber.context.ScenarioContext;
import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public class GymyouCommonSteps extends AbstractGymyouComponentSteps {
    @Mock
    private final JwtService jwtService;
    @Mock
    private final GymyouUserDetailsService userDetailsService;

    public GymyouCommonSteps(
            TestRestTemplate restTemplate,
            ScenarioContext scenarioContext,
            JwtService jwtService,
            GymyouUserDetailsService userDetailsService
    ) {
        super(restTemplate, scenarioContext);
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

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