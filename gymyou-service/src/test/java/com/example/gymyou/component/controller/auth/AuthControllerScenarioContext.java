package com.example.gymyou.component.controller.auth;

import io.cucumber.spring.ScenarioScope;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
@Getter
@Setter
public class AuthControllerScenarioContext {

    private ResponseEntity<String> response;
    private HttpHeaders headers;

    private String username;
    private String password;
    private boolean active = true;

    private String authenticatedUsername;
    private String authenticatedPassword;
}