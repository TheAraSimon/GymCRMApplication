package org.example.trainerworkloadservice.component.service;

import io.cucumber.spring.ScenarioScope;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
@Getter
@Setter
public class ServiceScenarioContext {
    private Exception exception;
}