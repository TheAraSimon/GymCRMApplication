package org.example.trainerworkloadservice.component.listener;

import io.cucumber.spring.ScenarioScope;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
@Getter
@Setter
public class ListenerScenarioContext {
    private Exception exception;
}