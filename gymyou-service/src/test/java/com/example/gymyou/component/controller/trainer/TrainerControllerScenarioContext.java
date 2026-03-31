package com.example.gymyou.component.controller.trainer;

import com.example.gymyou.model.Training;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import io.cucumber.spring.ScenarioScope;

import java.util.List;

@Getter
@Setter
@Component
@ScenarioScope
public class TrainerControllerScenarioContext {

    private HttpHeaders headers;
    private ResponseEntity<String> response;

    private String username;
    private boolean active;

    private List<Training> trainerTrainings;
}