package com.example.gymyou.cucumber.context;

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
public class ScenarioContext {
    private ResponseEntity<String> response;
    private HttpHeaders headers;
    private Long trainingId;
}