package com.example.gymyou.cucumber.stepdefs;

import com.example.gymyou.client.messaging.WorkloadEventMessage;
import com.example.gymyou.client.messaging.WorkloadEventPublisher;
import com.example.gymyou.client.trainerworkloadservice.TrainerWorkloadServiceClientAdapter;
import com.example.gymyou.client.trainerworkloadservice.dto.MonthSummary;
import com.example.gymyou.client.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.gymyou.client.trainerworkloadservice.dto.YearSummary;
import com.example.gymyou.cucumber.context.ScenarioContext;
import com.example.gymyou.cucumber.helper.GymyouTestDataHelper;
import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.TrainingRepository;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
@Slf4j
public class GymyouTrainingComponentSteps extends GymyouTestDataHelper {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private WorkloadEventPublisher workloadEventPublisher;

    @Autowired
    private TrainerWorkloadServiceClientAdapter trainerWorkloadServiceClientAdapter;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private ScenarioContext scenarioContext;

    @Given("trainer and trainee exist")
    public void trainerAndTraineeExist() {
        ensureTrainerExists("Ara.Simon", "Ara", "Simon", TrainingTypeName.FITNESS, true);
        ensureTraineeExists("George.Simon", "George", "Simon", true);
    }

    @When("the client sends a valid create training request")
    public void theClientSendsAValidCreateTrainingRequest() {
        String body = """
                {
                  "traineeUsername": "George.Simon",
                  "trainerUsername": "Ara.Simon",
                  "trainingName": "Health",
                  "trainingDate": "2025-03-10",
                  "trainingType": "FITNESS",
                  "durationMinutes": 90
                }
                """;

        sendPost("/api/trainings", body);
    }

    @When("the client sends an invalid create training request")
    public void theClientSendsAnInvalidCreateTrainingRequest() {
        String body = """
                {
                  "traineeUsername": "George.Simon",
                  "trainerUsername": "Ara.Simon",
                  "trainingName": "",
                  "trainingDate": "2025-03-10",
                  "trainingType": "FITNESS",
                  "durationMinutes": -1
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
                  "trainingName": "Health",
                  "trainingDate": "2025-03-10",
                  "trainingType": "FITNESS",
                  "durationMinutes": 90
                }
                """;

        sendPost("/api/trainings", body);
    }

    @When("the client sends a create training request for missing trainer")
    public void theClientSendsACreateTrainingRequestForMissingTrainer() {
        String body = """
                {
                  "traineeUsername": "George.Simon",
                  "trainerUsername": "Missing.Trainer",
                  "trainingName": "Health",
                  "trainingDate": "2025-03-10",
                  "trainingType": "FITNESS",
                  "durationMinutes": 90
                }
                """;

        sendPost("/api/trainings", body);
    }

    @And("a workload event should be published")
    public void aWorkloadEventShouldBePublished() {
        ArgumentCaptor<WorkloadEventMessage> messageCaptor =
                ArgumentCaptor.forClass(WorkloadEventMessage.class);

        verify(workloadEventPublisher).publish(
                messageCaptor.capture(),
                anyString(),
                anyString(),
                anyString()
        );

        WorkloadEventMessage message = messageCaptor.getValue();
        Assertions.assertEquals("Ara.Simon", message.getTrainerUsername());
        Assertions.assertEquals(90, message.getTrainingDurationMinutes());
    }

    @Given("a training exists")
    public void aTrainingExists() {
        TrainerEntity trainer = trainerRepository.findByUsername("Ara.Simon")
                .orElseGet(() -> {
                    TrainerEntity entity = new TrainerEntity();
                    entity.setFirstName("Ara");
                    entity.setLastName("Simon");
                    entity.setUsername("Ara.Simon");
                    entity.setPassword("encoded-password");
                    entity.setActive(true);
                    entity.setSpecialization(TrainingTypeName.FITNESS);
                    return trainerRepository.save(entity);
                });

        TraineeEntity trainee = traineeRepository.findByUsername("George.Simon")
                .orElseGet(() -> {
                    TraineeEntity entity = new TraineeEntity();
                    entity.setFirstName("George");
                    entity.setLastName("Simon");
                    entity.setUsername("George.Simon");
                    entity.setPassword("encoded-password");
                    entity.setActive(true);
                    return traineeRepository.save(entity);
                });

        TrainingEntity training = new TrainingEntity();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingName("Health");
        training.setTrainingDate(LocalDate.of(2025, 3, 10));
        training.setTrainingType(TrainingTypeName.FITNESS);
        training.setTrainingDuration(90);

        TrainingEntity saved = trainingRepository.save(training);
        scenarioContext.setTrainingId(saved.getId());
    }

    @When("the client deletes training with id {long}")
    public void theClientDeletesTrainingWithId(Long id) {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/api/trainings/" + id,
                HttpMethod.DELETE,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    @When("the client deletes the existing training")
    public void theClientDeletesTheExistingTraining() {
        Long trainingId = scenarioContext.getTrainingId();
        Assertions.assertNotNull(trainingId, "Training id should be stored in scenario context");

        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/api/trainings/" + trainingId,
                HttpMethod.DELETE,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    @And("a delete workload event should be published")
    public void aDeleteWorkloadEventShouldBePublished() {
        ArgumentCaptor<WorkloadEventMessage> messageCaptor =
                ArgumentCaptor.forClass(WorkloadEventMessage.class);

        verify(workloadEventPublisher).publish(
                messageCaptor.capture(),
                anyString(),
                anyString(),
                anyString()
        );

        WorkloadEventMessage message = messageCaptor.getValue();
        Assertions.assertEquals("Ara.Simon", message.getTrainerUsername());
        Assertions.assertEquals(90, message.getTrainingDurationMinutes());
    }

    @When("the client requests training types")
    public void theClientRequestsTrainingTypes() {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/api/trainings/types",
                HttpMethod.GET,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    @And("the response should contain available training types")
    public void theResponseShouldContainAvailableTrainingTypes() {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);

        for (TrainingTypeName typeName : TrainingTypeName.values()) {
            Assertions.assertTrue(
                    body.contains(typeName.name()),
                    "Response body should contain training type: " + typeName.name()
            );
        }
    }

    @Given("trainer workload service returns summary for trainer {string}")
    public void trainerWorkloadServiceReturnsSummaryForTrainer(String username) {
        MonthlyWorkloadResponse response = buildMonthlyWorkloadResponse(username);
        when(trainerWorkloadServiceClientAdapter.getSummary(username)).thenReturn(response);
    }

    @Given("trainer workload service is unavailable for trainer {string}")
    public void trainerWorkloadServiceIsUnavailableForTrainer(String username) {
        when(trainerWorkloadServiceClientAdapter.getSummary(username))
                .thenThrow(new RuntimeException("Trainer workload service unavailable"));
    }

    @When("the client requests training summary for trainer {string}")
    public void theClientRequestsTrainingSummaryForTrainer(String username) {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/api/trainings/summary/" + username,
                HttpMethod.GET,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    @And("the response should contain monthly workload summary for trainer {string}")
    public void theResponseShouldContainMonthlyWorkloadSummaryForTrainer(String username) {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains(username));
        Assertions.assertTrue(body.contains("Ara"));
        Assertions.assertTrue(body.contains("Simon"));
        Assertions.assertTrue(body.contains("2025"));
        Assertions.assertTrue(body.contains("180"));
    }

    @Then("the response status should be 500")
    public void theResponseStatusShouldBe500() {
        Assertions.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, scenarioContext.getResponse().getStatusCode());
    }

    private MonthlyWorkloadResponse buildMonthlyWorkloadResponse(String username) {
        MonthSummary monthSummary = new MonthSummary(3, 180);
        YearSummary yearSummary = new YearSummary(2025, java.util.List.of(monthSummary));

        return new MonthlyWorkloadResponse(
                username,
                "Ara",
                "Simon",
                true,
                java.util.List.of(yearSummary)
        );
    }

    private void sendPost(String path, String body) {
        HttpEntity<String> entity = new HttpEntity<>(body, scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + path,
                HttpMethod.POST,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }
}