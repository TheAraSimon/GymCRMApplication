package org.example.trainerworkloadservice.component.listener;

import io.cucumber.spring.ScenarioScope;
import lombok.Getter;
import lombok.Setter;
import org.example.trainerworkloadservice.dto.WorkloadEventMessage;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
@Getter
@Setter
public class ListenerScenarioContext {
    private Exception exception;
    private WorkloadEventMessage capturedEvent;
}