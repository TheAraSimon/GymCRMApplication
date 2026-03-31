package org.example.trainerworkloadservice.component.controller.stepdefs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import org.example.trainerworkloadservice.component.controller.ControllerScenarioContext;
import org.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import org.example.trainerworkloadservice.exception.TrainerNotFoundException;
import org.example.trainerworkloadservice.service.TrainerTrainingSummaryService;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@RequiredArgsConstructor
public class WorkloadControllerComponentSteps {

    private final MockMvc mockMvc;
    private final ControllerScenarioContext controllerScenarioContext;
    private final ObjectMapper objectMapper;
    private final TrainerTrainingSummaryService trainerTrainingSummaryService;

    @Value("${app.security.api-key.header}")
    private String apiKeyHeader;

    @Value("${app.security.api-key.value}")
    private String apiKeyValue;

    @Given("workload service returns summary for username {string}")
    public void workloadServiceReturnsSummaryForUsername(String username) {
        MonthlyWorkloadResponse response = MonthlyWorkloadResponse.builder()
                .trainerUsername(username)
                .trainerFirstName("Ara")
                .trainerLastName("Simon")
                .trainerStatus(true)
                .years(List.of())
                .build();

        Mockito.when(trainerTrainingSummaryService.getTrainerMonthlySummary(username))
                .thenReturn(response);
    }

    @Given("workload service has no summary for username {string}")
    public void workloadServiceHasNoSummaryForUsername(String username) {
        Mockito.when(trainerTrainingSummaryService.getTrainerMonthlySummary(username))
                .thenThrow(new TrainerNotFoundException(username));
    }

    @When("I request workload summary for {string} with valid API key")
    public void iRequestWorkloadSummaryWithValidApiKey(String username) throws Exception {
        MvcResult result = mockMvc.perform(
                get("/api/workload/summary/{username}", username)
                        .header(apiKeyHeader, apiKeyValue)
                        .contentType(APPLICATION_JSON)
        ).andReturn();

        controllerScenarioContext.setMvcResult(result);
    }

    @When("I request workload summary for {string} without API key")
    public void iRequestWorkloadSummaryWithoutApiKey(String username) throws Exception {
        MvcResult result = mockMvc.perform(
                get("/api/workload/summary/{username}", username)
                        .contentType(APPLICATION_JSON)
        ).andReturn();

        controllerScenarioContext.setMvcResult(result);
    }

    @When("I request workload summary for {string} with invalid API key")
    public void iRequestWorkloadSummaryWithInvalidApiKey(String username) throws Exception {
        MvcResult result = mockMvc.perform(
                get("/api/workload/summary/{username}", username)
                        .header(apiKeyHeader, "wrong-key")
                        .contentType(APPLICATION_JSON)
        ).andReturn();

        controllerScenarioContext.setMvcResult(result);
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int status) {
        Assertions.assertNotNull(controllerScenarioContext.getMvcResult());
        Assertions.assertEquals(status, controllerScenarioContext.getMvcResult().getResponse().getStatus());
    }

    @Then("the response should contain trainer username {string}")
    public void theResponseShouldContainTrainerUsername(String username) throws Exception {
        String body = controllerScenarioContext.getMvcResult().getResponse().getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        Assertions.assertEquals(username, root.get("trainerUsername").asText());
    }
}