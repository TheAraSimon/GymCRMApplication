package com.example.gymyou.component.controller.trainee;

import com.example.gymyou.model.Training;
import io.cucumber.spring.ScenarioScope;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ScenarioScope
@Getter
@Setter
public class TraineeControllerScenarioContext {
    private ResponseEntity<String> response;
    private HttpHeaders headers;

    private String username;
    private boolean active;

    private List<Training> traineeTrainings;
    private List<String> existingTrainerUsernames;
}