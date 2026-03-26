package org.example.trainerworkloadservice.integration.stepdefs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import org.example.trainerworkloadservice.integration.ScenarioContext;
import org.example.trainerworkloadservice.document.TrainerTrainingSummaryDocument;
import org.example.trainerworkloadservice.document.TrainingMonthSummary;
import org.example.trainerworkloadservice.document.TrainingYearSummary;
import org.example.trainerworkloadservice.repository.TrainerTrainingSummaryRepository;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.util.List;

@RequiredArgsConstructor
public class WorkloadControllerSteps {

    private final TrainerTrainingSummaryRepository repository;
    private final ScenarioContext scenarioContext;
    private final TestRestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @LocalServerPort
    private int port;

    @Value("${app.security.api-key.header}")
    private String apiKeyHeader;

    @Value("${app.security.api-key.value}")
    private String apiKeyValue;

    @Given("trainer summary exists for username {string}")
    public void trainerSummaryExistsForUsername(String username) {
        TrainerTrainingSummaryDocument document = TrainerTrainingSummaryDocument.builder()
                .trainerUsername(username)
                .trainerFirstName("Ara")
                .trainerLastName("Simon")
                .trainerStatus(true)
                .years(List.of(
                        TrainingYearSummary.builder()
                                .year(2025)
                                .months(List.of(
                                        TrainingMonthSummary.builder()
                                                .month(3)
                                                .trainingsSummaryDurationInMinutes(120)
                                                .build()
                                ))
                                .build()
                ))
                .build();

        repository.save(document);
    }

    @When("I request workload summary for {string} with valid API key")
    public void iRequestWorkloadSummaryWithValidApiKey(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(apiKeyHeader, apiKeyValue);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                String.format("http://localhost:%s/api/workload/summary/%s", port, username),
                HttpMethod.GET,
                entity,
                String.class
        );

        scenarioContext.setResponse(response);
    }

    @When("I request workload summary for {string} without API key")
    public void iRequestWorkloadSummaryWithoutApiKey(String username) {
        HttpEntity<Void> entity = new HttpEntity<>(new HttpHeaders());

        ResponseEntity<String> response = restTemplate.exchange(
                String.format("http://localhost:%s/api/workload/summary/%s", port, username),
                HttpMethod.GET,
                entity,
                String.class
        );

        scenarioContext.setResponse(response);
    }

    @When("I request workload summary for {string} with invalid API key")
    public void iRequestWorkloadSummaryWithInvalidApiKey(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.set(apiKeyHeader, "wrong-key");

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<String> response = restTemplate.exchange(
                String.format("http://localhost:%s/api/workload/summary/%s", port, username),
                HttpMethod.GET,
                entity,
                String.class
        );

        scenarioContext.setResponse(response);
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int status) {
        Assertions.assertNotNull(scenarioContext.getResponse());
        Assertions.assertEquals(status, scenarioContext.getResponse().getStatusCode().value());
    }

    @Then("the response should contain trainer username {string}")
    public void theResponseShouldContainTrainerUsername(String username) throws Exception {
        JsonNode root = objectMapper.readTree(scenarioContext.getResponse().getBody());
        Assertions.assertEquals(username, root.get("trainerUsername").asText());
    }
}