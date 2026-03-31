package com.example.gymyou.component.controller.training;

import io.cucumber.spring.ScenarioScope;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ScenarioScope
public class TrainingControllerScenarioContext {

    private HttpHeaders headers;
    private ResponseEntity<String> response;

    private Long existingTrainingId;
}