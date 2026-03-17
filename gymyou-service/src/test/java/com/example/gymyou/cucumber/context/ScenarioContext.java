package com.example.gymyou.cucumber.context;

import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
public class ScenarioContext {
    private ResponseEntity<String> response;
    private HttpHeaders headers;
    private Long trainingId;

    public void clear() {
        response = null;
        headers = null;
        trainingId = null;
    }
}