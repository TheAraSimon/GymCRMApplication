package com.example.gymyou.component.controller.auth.stepdefs;

import com.example.gymyou.component.controller.auth.AuthControllerScenarioContext;
import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.security.BruteForceProtector;
import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
import com.example.gymyou.service.users.UserAuthenticationService;
import com.example.gymyou.service.users.UserService;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Assertions;
import org.mockito.ArgumentMatchers;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor
public class AuthComponentSteps {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate;
    private final AuthControllerScenarioContext scenarioContext;
    private final UserAuthenticationService userAuthenticationService;
    private final UserService userService;
    private final BruteForceProtector bruteForceProtector;
    private final JwtService jwtService;
    private final GymyouUserDetailsService gymyouUserDetailsService;

    @Given("a user exists with username {string} and password {string}")
    public void aUserExistsWithUsernameAndPassword(String username, String password) {
        scenarioContext.setUsername(username);
        scenarioContext.setPassword(password);
        scenarioContext.setActive(true);
    }

    @Given("an inactive user exists with username {string} and password {string}")
    public void anInactiveUserExistsWithUsernameAndPassword(String username, String password) {
        scenarioContext.setUsername(username);
        scenarioContext.setPassword(password);
        scenarioContext.setActive(false);
    }

    @Given("an authenticated user {string} with password {string}")
    public void anAuthenticatedUserWithPassword(String username, String password) {
        scenarioContext.setAuthenticatedUsername(username);
        scenarioContext.setAuthenticatedPassword(password);

        when(bruteForceProtector.isLocked(username)).thenReturn(false);
        when(userAuthenticationService.login(
                ArgumentMatchers.eq(username),
                ArgumentMatchers.eq(password)
        )).thenReturn("component-test-token");

        UserDetails user = User.withUsername(username)
                .password("ignored")
                .authorities("ROLE_TRAINER")
                .build();

        when(jwtService.extractToken(ArgumentMatchers.any())).thenReturn("component-test-token");
        when(jwtService.extractUsername("component-test-token")).thenReturn(username);
        when(jwtService.isTokenValid(
                ArgumentMatchers.eq("component-test-token"),
                ArgumentMatchers.any(UserDetails.class)
        )).thenReturn(true);
        when(gymyouUserDetailsService.loadUserByUsername(username)).thenReturn(user);

        String body = """
                {
                  "username": "%s",
                  "password": "%s"
                }
                """.formatted(username, password);

        HttpHeaders loginHeaders = new HttpHeaders();
        loginHeaders.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> loginResponse = restTemplate.exchange(
                buildUrl("/api/login"),
                HttpMethod.POST,
                new HttpEntity<>(body, loginHeaders),
                String.class
        );

        Assertions.assertEquals(
                HttpStatus.OK,
                loginResponse.getStatusCode(),
                "Expected login to succeed for authenticated setup"
        );

        String authorization = loginResponse.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        Assertions.assertNotNull(
                authorization,
                "Login response must contain Authorization header for authenticated setup"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, authorization);
        scenarioContext.setHeaders(headers);
    }

    @Given("no authentication token")
    public void noAuthenticationToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        scenarioContext.setHeaders(headers);
    }

    @When("the client sends a valid login request with username {string} and password {string}")
    public void theClientSendsAValidLoginRequestWithUsernameAndPassword(String username, String password) {
        when(bruteForceProtector.isLocked(username)).thenReturn(false);

        if (!scenarioContext.isActive() && username.equals(scenarioContext.getUsername())) {
            doThrow(new AuthenticationException("User is inactive"))
                    .when(userAuthenticationService)
                    .login(
                            ArgumentMatchers.eq(username),
                            ArgumentMatchers.eq(password)
                    );
        } else if (username.equals(scenarioContext.getUsername())
                && password.equals(scenarioContext.getPassword())) {
            when(userAuthenticationService.login(
                    ArgumentMatchers.eq(username),
                    ArgumentMatchers.eq(password)
            )).thenReturn("generated-jwt-token");
        } else {
            doThrow(new AuthenticationException("Bad credentials"))
                    .when(userAuthenticationService)
                    .login(
                            ArgumentMatchers.eq(username),
                            ArgumentMatchers.eq(password)
                    );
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
            String username,
            String oldPassword,
            String newPassword
    ) {
        boolean validKnownUser =
                username.equals(scenarioContext.getUsername())
                        && oldPassword.equals(scenarioContext.getPassword());

        if (!validKnownUser) {
            doThrow(new AuthenticationException("Old password is incorrect"))
                    .when(userService)
                    .changePassword(
                            ArgumentMatchers.eq(username),
                            ArgumentMatchers.eq(oldPassword),
                            ArgumentMatchers.eq(newPassword)
                    );
        }

        String body = """
                {
                  "username": "%s",
                  "oldPassword": "%s",
                  "newPassword": "%s"
                }
                """.formatted(username, oldPassword, newPassword);

        sendPut("/api/change-password", body);
    }

    @Then("the response status should be 200")
    public void theResponseStatusShouldBe200() {
        Assertions.assertEquals(HttpStatus.OK, scenarioContext.getResponse().getStatusCode());
    }

    @Then("the response status should be 401")
    public void theResponseStatusShouldBe401() {
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, scenarioContext.getResponse().getStatusCode());
    }

    @And("the response should contain authorization header")
    public void theResponseShouldContainAuthorizationHeader() {
        String authorization = scenarioContext.getResponse().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        Assertions.assertNotNull(authorization);
        Assertions.assertTrue(authorization.startsWith("Bearer "));
    }

    private void sendPost(String path, String body) {
        HttpHeaders headers = getOrCreateJsonHeaders();
        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.POST,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    private void sendPut(String path, String body) {
        HttpHeaders headers = getOrCreateJsonHeaders();
        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.PUT,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    private HttpHeaders getOrCreateJsonHeaders() {
        HttpHeaders headers = scenarioContext.getHeaders();
        if (headers == null) {
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            scenarioContext.setHeaders(headers);
        } else if (headers.getContentType() == null) {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }
        return headers;
    }

    private String buildUrl(String path) {
        return String.format("http://localhost:%s%s", port, path);
    }
}