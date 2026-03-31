package com.example.gymyou.component.controller.trainer;

import io.cucumber.junit.platform.engine.Constants;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/component/controller/trainer")
@ConfigurationParameter(
        key = Constants.GLUE_PROPERTY_NAME,
        value = "pretty, com.example.gymyou.component.controller.trainer")
@ConfigurationParameter(
        key = Constants.PLUGIN_PROPERTY_NAME,
        value = "pretty, html:target/cucumber-trainer-controller-component.html")
public class CucumberTrainerControllerComponentTest {
}
