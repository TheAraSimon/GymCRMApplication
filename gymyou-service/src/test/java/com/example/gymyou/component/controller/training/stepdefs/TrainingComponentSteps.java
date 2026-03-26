package com.example.gymyou.component.controller.training.stepdefs;

import com.example.gymyou.client.trainerworkloadservice.dto.MonthSummary;
import com.example.gymyou.client.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.gymyou.client.trainerworkloadservice.dto.YearSummary;
import com.example.gymyou.component.controller.training.TrainingControllerScenarioContext;
import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.exception.TrainingNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
import com.example.gymyou.service.trainee.TraineeService;
import com.example.gymyou.service.trainer.TrainerService;
import com.example.gymyou.service.training.TrainingService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Assertions;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor
public class TrainingComponentSteps {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate;
    private final TrainingControllerScenarioContext scenarioContext;
    private final TrainingService trainingService;
    private final TrainerService trainerService;
    private final TraineeService traineeService;
    private final JwtService jwtService;
    private final GymyouUserDetailsService gymyouUserDetailsService;
    private final ObjectMapper objectMapper;

    @Given("an authenticated user {string}")
    public void anAuthenticatedUser(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer training-component-token");
        scenarioContext.setHeaders(headers);

        UserDetails user = User.withUsername(username)
                .password("ignored")
                .authorities("ROLE_TRAINER")
                .build();

        when(jwtService.extractToken(any())).thenReturn("training-component-token");
        when(jwtService.extractUsername("training-component-token")).thenReturn(username);
        when(jwtService.isTokenValid(eq("training-component-token"), any(UserDetails.class))).thenReturn(true);
        when(gymyouUserDetailsService.loadUserByUsername(username)).thenReturn(user);
    }

    @Given("no authentication token")
    public void noAuthenticationToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        scenarioContext.setHeaders(headers);
    }

    @Then("the response status should be 200")
    public void theResponseStatusShouldBe200() {
        Assertions.assertEquals(HttpStatus.OK, scenarioContext.getResponse().getStatusCode());
    }

    @Then("the response status should be 400")
    public void theResponseStatusShouldBe400() {
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, scenarioContext.getResponse().getStatusCode());
    }

    @Then("the response status should be 401")
    public void theResponseStatusShouldBe401() {
        Assertions.assertEquals(HttpStatus.UNAUTHORIZED, scenarioContext.getResponse().getStatusCode());
    }

    @Then("the response status should be 404")
    public void theResponseStatusShouldBe404() {
        Assertions.assertEquals(HttpStatus.NOT_FOUND, scenarioContext.getResponse().getStatusCode());
    }

    @Then("the response status should be 500")
    public void theResponseStatusShouldBe500() {
        Assertions.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, scenarioContext.getResponse().getStatusCode());
    }

    @Given("trainer and trainee exist")
    public void trainerAndTraineeExist() {
        when(trainerService.getTrainerByUsername("Ara.Simon"))
                .thenReturn(buildTrainer("Ara.Simon", "Ara", "Simon", true, TrainingTypeName.FITNESS));

        when(traineeService.getTraineeByUsername("George.Simon"))
                .thenReturn(buildTrainee("George.Simon", "George", "Simon", true));
    }

    @Given("a trainer exists with username {string}")
    public void aTrainerExistsWithUsername(String username) {
        when(trainerService.getTrainerByUsername(username))
                .thenReturn(buildTrainer(username, "Ara", "Simon", true, TrainingTypeName.FITNESS));
    }

    @Given("a trainee exists with username {string}")
    public void aTraineeExistsWithUsername(String username) {
        when(traineeService.getTraineeByUsername(username))
                .thenReturn(buildTrainee(username, "George", "Simon", true));
    }

    @Given("a training exists")
    public void aTrainingExists() {
        Long trainingId = 1L;
        scenarioContext.setExistingTrainingId(trainingId);
        doNothing().when(trainingService).delete(trainingId);
    }

    @When("the client sends a valid create training request")
    public void theClientSendsAValidCreateTrainingRequest() {
        String body = """
                {
                  "traineeUsername": "George.Simon",
                  "trainerUsername": "Ara.Simon",
                  "trainingName": "Morning Fitness",
                  "trainingDate": "2025-03-15",
                  "trainingType": "FITNESS",
                  "durationMinutes": 60
                }
                """;

        when(trainingService.create(
                eq("George.Simon"),
                eq("Ara.Simon"),
                eq("Morning Fitness"),
                eq(LocalDate.of(2025, 3, 15)),
                eq(TrainingTypeName.FITNESS),
                eq(60)
        )).thenReturn(new Training());

        sendPost("/api/trainings", body);
    }

    @When("the client sends an invalid create training request")
    public void theClientSendsAnInvalidCreateTrainingRequest() {
        String body = """
                {
                  "traineeUsername": "",
                  "trainerUsername": "Ara.Simon",
                  "trainingName": "",
                  "trainingDate": "invalid-date",
                  "trainingType": "FITNESS",
                  "durationMinutes": -10
                }
                """;

        sendPost("/api/trainings", body);
    }

    @When("the client sends a create training request for missing trainee")
    public void theClientSendsACreateTrainingRequestForMissingTrainee() {
        String body = """
                {
                  "traineeUsername": "Missing.Trainee",
                  "trainerUsername": "Ara.Simon",
                  "trainingName": "Morning Fitness",
                  "trainingDate": "2025-03-15",
                  "trainingType": "FITNESS",
                  "durationMinutes": 60
                }
                """;

        when(trainingService.create(
                eq("Missing.Trainee"),
                eq("Ara.Simon"),
                eq("Morning Fitness"),
                eq(LocalDate.of(2025, 3, 15)),
                eq(TrainingTypeName.FITNESS),
                eq(60)
        )).thenThrow(new TraineeNotFoundException("Trainee not found"));

        sendPost("/api/trainings", body);
    }

    @When("the client sends a create training request for missing trainer")
    public void theClientSendsACreateTrainingRequestForMissingTrainer() {
        String body = """
                {
                  "traineeUsername": "George.Simon",
                  "trainerUsername": "Missing.Trainer",
                  "trainingName": "Morning Fitness",
                  "trainingDate": "2025-03-15",
                  "trainingType": "FITNESS",
                  "durationMinutes": 60
                }
                """;

        when(trainingService.create(
                eq("George.Simon"),
                eq("Missing.Trainer"),
                eq("Morning Fitness"),
                eq(LocalDate.of(2025, 3, 15)),
                eq(TrainingTypeName.FITNESS),
                eq(60)
        )).thenThrow(new TrainerNotFoundException("Trainer not found"));

        sendPost("/api/trainings", body);
    }

    @When("the client deletes the existing training")
    public void theClientDeletesTheExistingTraining() {
        Long trainingId = scenarioContext.getExistingTrainingId();
        sendDelete(String.format("/api/trainings/%s", trainingId));
    }

    @When("the client deletes training with id {long}")
    public void theClientDeletesTrainingWithId(Long trainingId) {
        doThrow(new TrainingNotFoundException("Training not found"))
                .when(trainingService)
                .delete(trainingId);

        sendDelete(String.format("/api/trainings/%s", trainingId));
    }

    @When("the client requests training types")
    public void theClientRequestsTrainingTypes() {
        when(trainingService.getTrainingTypes()).thenReturn(List.of(
                TrainingTypeName.FITNESS,
                TrainingTypeName.YOGA
        ));

        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());

        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl("/api/trainings/types"),
                HttpMethod.GET,
                entity,
                String.class
        );

        scenarioContext.setResponse(response);
    }

    @And("the response should contain available training types")
    public void theResponseShouldContainAvailableTrainingTypes() throws Exception {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        Assertions.assertTrue(root.isArray(), "Expected training types array");
        Assertions.assertFalse(root.isEmpty(), "Training types response should not be empty");
    }

    @Given("trainer workload service returns summary for trainer {string}")
    public void trainerWorkloadServiceReturnsSummaryForTrainer(String username) {
        MonthSummary monthSummary = new MonthSummary(3, 180);
        YearSummary yearSummary = new YearSummary(2025, List.of(monthSummary));
        MonthlyWorkloadResponse response = new MonthlyWorkloadResponse(
                username,
                "Ara",
                "Simon",
                true,
                List.of(yearSummary)
        );

        when(trainingService.getTrainerMonthlySummary(username)).thenReturn(response);
    }

    @Given("trainer workload service is unavailable for trainer {string}")
    public void trainerWorkloadServiceIsUnavailableForTrainer(String username) {
        when(trainingService.getTrainerMonthlySummary(username))
                .thenThrow(new RuntimeException("Trainer workload service unavailable"));
    }

    @When("the client requests training summary for trainer {string}")
    public void theClientRequestsTrainingSummaryForTrainer(String username) throws Exception {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());

        ResponseEntity<MonthlyWorkloadResponse> response = restTemplate.exchange(
                buildUrl(String.format("/api/trainings/summary/%s", username)),
                HttpMethod.GET,
                entity,
                MonthlyWorkloadResponse.class
        );

        String serializedBody = null;
        if (response.getBody() != null) {
            serializedBody = objectMapper.writeValueAsString(response.getBody());
        }

        scenarioContext.setResponse(new ResponseEntity<>(
                serializedBody,
                response.getHeaders(),
                response.getStatusCode()
        ));
    }

    @And("the response should contain monthly workload summary for trainer {string}")
    public void theResponseShouldContainMonthlyWorkloadSummaryForTrainer(String username) throws Exception {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        String compact = root.toString();

        Assertions.assertTrue(compact.contains(username));
        Assertions.assertTrue(compact.contains("Ara"));
        Assertions.assertTrue(compact.contains("Simon"));
        Assertions.assertTrue(compact.contains("2025"));
        Assertions.assertTrue(compact.contains("3"));
        Assertions.assertTrue(compact.contains("180"));
    }

    private Trainer buildTrainer(
            String username,
            String firstName,
            String lastName,
            boolean active,
            TrainingTypeName specialization
    ) {
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setActive(active);
        trainer.setSpecialization(specialization);
        trainer.setPassword("generatedPass123");
        return trainer;
    }

    private Trainee buildTrainee(
            String username,
            String firstName,
            String lastName,
            boolean active
    ) {
        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setActive(active);
        trainee.setPassword("generatedPass123");
        return trainee;
    }

    private void sendDelete(String path) {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.DELETE,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    private void sendPost(String path, String body) {
        HttpEntity<String> entity = new HttpEntity<>(body, getOrCreateJsonHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.POST,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    private HttpHeaders getOrCreateJsonHeaders() {
        HttpHeaders headers = scenarioContext.getHeaders();
        if (headers == null) {
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            scenarioContext.setHeaders(headers);
        } else if (headers.getContentType() == null) {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }
        return headers;
    }

    private String getResponseBody() {
        return scenarioContext.getResponse() == null ? null : scenarioContext.getResponse().getBody();
    }

    private String buildUrl(String path) {
        return String.format("http://localhost:%s%s", port, path);
    }
}