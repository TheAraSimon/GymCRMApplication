package org.example.trainerworkloadservice.component.controller;

import io.cucumber.spring.ScenarioScope;
import lombok.Getter;
import lombok.Setter;
import org.springframework.test.web.servlet.MvcResult;

@ScenarioScope
@Getter
@Setter
public class ControllerScenarioContext {
    private MvcResult mvcResult;
    private Exception exception;
}