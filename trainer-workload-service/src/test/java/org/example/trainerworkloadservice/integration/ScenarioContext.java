package org.example.trainerworkloadservice.integration;

import io.cucumber.spring.ScenarioScope;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
@Getter
@Setter
public class ScenarioContext {
    private ResponseEntity<String> response;
    private Exception exception;
}