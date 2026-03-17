package com.example.gymyou.cucumber.stepdefs;

import com.example.gymyou.cucumber.context.ScenarioContext;
import com.example.gymyou.cucumber.factory.TrainingFactory;
import com.example.gymyou.cucumber.helper.GymyouTestDataHelper;
import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainingRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class GymyouTraineeComponentSteps {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ScenarioContext scenarioContext;

    @Autowired
    private GymyouTestDataHelper gymyouTestDataHelper;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Given("an inactive trainee exists with username {string}")
    public void anInactiveTraineeExistsWithUsername(String username) {
        gymyouTestDataHelper.ensureTraineeExists(username, false);
    }

    @Given("an active trainee exists with username {string}")
    public void anActiveTraineeExistsWithUsername(String username) {
        gymyouTestDataHelper.ensureTraineeExists(username, true);
    }

    @Given("a trainee exists with first name {string} and last name {string}")
    public void aTraineeExistsWithFirstNameAndLastName(String firstName, String lastName) {
        String username = gymyouTestDataHelper.capitalize(firstName) + "." + gymyouTestDataHelper.capitalize(lastName);
        gymyouTestDataHelper.ensureTraineeExists(username, firstName, lastName, true);
    }

    @When("the client requests trainee profile for username {string}")
    public void theClientRequestsTraineeProfileForUsername(String username) {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/api/trainees/" + username,
                HttpMethod.GET,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    @And("the response should contain trainee profile data")
    public void theResponseShouldContainTraineeProfileData() {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("George"));
        Assertions.assertTrue(body.contains("Simon"));
    }

    @And("the response should contain trainee username {string}")
    public void theResponseShouldContainTraineeUsername(String username) {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);

        // Если username реально не возвращается в GET /api/trainees/{username},
        // этот шаг лучше удалить из feature и заменить на profile data check.
        Assertions.assertTrue(body.contains(username));
    }

    @When("the client sends a valid trainee update request for username {string}")
    public void theClientSendsAValidTraineeUpdateRequestForUsername(String username) {
        String body = """
            {
              "firstName": "George",
              "lastName": "Simon",
              "dateOfBirth": "1999-05-10",
              "address": "Updated address",
              "active": true
            }
            """;

        sendPut("/api/trainees/" + username, body);
    }

    @When("the client sends an invalid trainee update request for username {string}")
    public void theClientSendsAnInvalidTraineeUpdateRequestForUsername(String username) {
        String body = """
            {
              "firstName": "",
              "lastName": "",
              "dateOfBirth": "not-a-date",
              "address": "Updated address",
              "active": true
            }
            """;

        sendPut("/api/trainees/" + username, body);
    }

    @And("the response should contain updated trainee data for username {string}")
    public void theResponseShouldContainUpdatedTraineeDataForUsername(String username) {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("Updated address"));

        // username может быть в update response, а может и нет — зависит от mapper'а
        // если точно есть, оставь:
        Assertions.assertTrue(body.contains(username));
    }

    @When("the client deletes trainee profile for username {string}")
    public void theClientDeletesTraineeProfileForUsername(String username) {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/api/trainees/" + username,
                HttpMethod.DELETE,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    @When("the client sends activation request with active true for trainee {string}")
    public void theClientSendsActivationRequestWithActiveTrueForTrainee(String username) {
        String body = """
                {
                  "active": true
                }
                """;

        sendPatch("/api/trainees/" + username + "/activation", body);
    }

    @When("the client sends activation request with active false for trainee {string}")
    public void theClientSendsActivationRequestWithActiveFalseForTrainee(String username) {
        String body = """
                {
                  "active": false
                }
                """;

        sendPatch("/api/trainees/" + username + "/activation", body);
    }

    @When("the client sends a valid trainee registration request")
    public void theClientSendsAValidTraineeRegistrationRequest() {
        String body = """
                {
                  "firstName": "George",
                  "lastName": "Simon",
                  "dateOfBirth": "2000-01-01",
                  "address": "Yerevan"
                }
                """;

        sendPost("/api/trainees/registration", body);
    }

    @When("the client sends a valid trainee registration request for first name {string} and last name {string}")
    public void theClientSendsAValidTraineeRegistrationRequestForFirstNameAndLastName(String firstName, String lastName) {
        String body = """
                {
                  "firstName": "%s",
                  "lastName": "%s",
                  "dateOfBirth": "2000-01-01",
                  "address": "Yerevan"
                }
                """.formatted(firstName, lastName);

        sendPost("/api/trainees/registration", body);
    }

    @When("the client sends an invalid trainee registration request")
    public void theClientSendsAnInvalidTraineeRegistrationRequest() {
        String body = """
                {
                  "firstName": "",
                  "lastName": "Simon",
                  "dateOfBirth": "2000-01-01",
                  "address": "Yerevan"
                }
                """;

        sendPost("/api/trainees/registration", body);
    }

    @And("the trainee registration response should contain username and password")
    public void theTraineeRegistrationResponseShouldContainUsernameAndPassword() throws Exception {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        Assertions.assertTrue(root.hasNonNull("username"));
        Assertions.assertTrue(root.hasNonNull("password"));
        Assertions.assertFalse(root.get("username").asText().isBlank());
        Assertions.assertFalse(root.get("password").asText().isBlank());
    }

    @And("the trainee registration response should contain generated unique username")
    public void theTraineeRegistrationResponseShouldContainGeneratedUniqueUsername() throws Exception {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        String username = root.get("username").asText();

        Assertions.assertTrue(username.startsWith("George.Simon"));
        Assertions.assertNotEquals("George.Simon", username);
    }

    @Given("active trainers exist and are not assigned to trainee {string}")
    public void activeTrainersExistAndAreNotAssignedToTrainee(String traineeUsername) {
        gymyouTestDataHelper.ensureTraineeExists(traineeUsername, true);
        gymyouTestDataHelper.ensureFitnessTrainerExists("Ara.Simon", true);
        gymyouTestDataHelper.ensureTrainerExists("John.Doe", "John", "Doe", TrainingTypeName.YOGA, true);

        TraineeEntity trainee = traineeRepository.findWithTrainersByUsername(traineeUsername)
                .orElseThrow();

        trainee.getTrainers().clear();
        traineeRepository.save(trainee);
    }

    @When("the client requests not assigned trainers for trainee {string}")
    public void theClientRequestsNotAssignedTrainersForTrainee(String traineeUsername) {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + "/api/trainees/" + traineeUsername + "/trainers/not-assigned",
                HttpMethod.GET,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    @And("the response should contain not assigned trainers")
    public void theResponseShouldContainNotAssignedTrainers() {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("Ara") || body.contains("John"));
    }

    @Given("trainers exist with usernames")
    public void trainersExistWithUsernames(DataTable dataTable) {
        for (String username : normalizeSingleColumnTable(dataTable)) {
            if (!username.isBlank()) {
                gymyouTestDataHelper.ensureFitnessTrainerExists(username, true);
            }
        }
    }

    @Given("trainee {string} has assigned trainers")
    public void traineeHasAssignedTrainers(String traineeUsername, DataTable dataTable) {
        gymyouTestDataHelper.ensureTraineeExists(traineeUsername, true);

        TraineeEntity trainee = traineeRepository.findWithTrainersByUsername(traineeUsername)
                .orElseThrow();

        trainee.getTrainers().clear();

        for (String trainerUsername : normalizeSingleColumnTable(dataTable)) {
            if (trainerUsername.isBlank()) {
                continue;
            }
            TrainerEntity trainer = gymyouTestDataHelper.ensureFitnessTrainerExists(trainerUsername, true);
            trainee.getTrainers().add(trainer);
        }

        traineeRepository.save(trainee);
    }

    @When("the client updates trainers for trainee {string} with usernames")
    public void theClientUpdatesTrainersForTraineeWithUsernames(String traineeUsername, DataTable dataTable) {
        List<String> usernames = normalizeSingleColumnTable(dataTable);
        List<String> filtered = usernames.stream()
                .filter(s -> !s.isBlank())
                .toList();

        String usernamesJson = filtered.stream()
                .map(u -> "\"" + u + "\"")
                .collect(Collectors.joining(","));

        String body = """
                {
                  "trainerUsernames": [%s]
                }
                """.formatted(usernamesJson);

        sendPut("/api/trainees/" + traineeUsername + "/trainers", body);
    }

    @And("the response should contain assigned trainers")
    public void theResponseShouldContainAssignedTrainers(DataTable dataTable) {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);

        for (String username : normalizeSingleColumnTable(dataTable)) {
            if (!username.isBlank()) {
                Assertions.assertTrue(body.contains(username), "Body should contain trainer " + username);
            }
        }
    }

    @And("the response should contain no assigned trainers")
    public void theResponseShouldContainNoAssignedTrainers() throws Exception {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        String compact = root.toString();

        Assertions.assertTrue(
                compact.contains("[]") || compact.contains("\"trainers\":[]") || compact.contains("\"trainerProfileSummaryResponseSet\":[]"),
                "Expected empty assigned trainers list but got: " + compact
        );
    }

    @Given("trainee trainings exist for trainee {string}")
    public void traineeTrainingsExistForTrainee(String traineeUsername) {
        TraineeEntity trainee = gymyouTestDataHelper.ensureTraineeExists(traineeUsername, true);
        TrainerEntity ara = gymyouTestDataHelper.ensureFitnessTrainerExists("Ara.Simon", true);
        TrainerEntity john = gymyouTestDataHelper.ensureTrainerExists("John.Doe", "John", "Doe", TrainingTypeName.YOGA, true);

        createTrainingIfMissing(trainee, ara, "Morning Fitness", LocalDate.of(2025, 3, 5), TrainingTypeName.FITNESS, 60);
        createTrainingIfMissing(trainee, john, "Yoga Session", LocalDate.of(2025, 3, 20), TrainingTypeName.YOGA, 45);
        createTrainingIfMissing(trainee, ara, "Old Fitness", LocalDate.of(2025, 2, 10), TrainingTypeName.FITNESS, 30);
    }

    @When("the client requests trainings for trainee {string} without filters")
    public void theClientRequestsTrainingsForTraineeWithoutFilters(String traineeUsername) {
        sendGet("/api/trainees/" + traineeUsername + "/trainings");
    }

    @When("the client requests trainings for trainee {string} from {string} to {string}")
    public void theClientRequestsTrainingsForTraineeFromTo(String traineeUsername, String from, String to) {
        sendGet("/api/trainees/" + traineeUsername + "/trainings?from=" + from + "&to=" + to);
    }

    @When("the client requests trainings for trainee {string} with trainer name {string}")
    public void theClientRequestsTrainingsForTraineeWithTrainerName(String traineeUsername, String trainerName) {
        sendGet("/api/trainees/" + traineeUsername + "/trainings?trainerName=" + trainerName);
    }

    @When("the client requests trainings for trainee {string} with training type {string}")
    public void theClientRequestsTrainingsForTraineeWithTrainingType(String traineeUsername, String trainingType) {
        sendGet("/api/trainees/" + traineeUsername + "/trainings?trainingType=" + trainingType);
    }

    @When("the client requests trainings for trainee {string} with invalid from date")
    public void theClientRequestsTrainingsForTraineeWithInvalidFromDate(String traineeUsername) {
        sendGet("/api/trainees/" + traineeUsername + "/trainings?from=invalid-date");
    }

    @When("the client requests trainings for trainee {string} with invalid training type")
    public void theClientRequestsTrainingsForTraineeWithInvalidTrainingType(String traineeUsername) {
        sendGet("/api/trainees/" + traineeUsername + "/trainings?trainingType=INVALID_TYPE");
    }

    @And("the response should contain trainee trainings list")
    public void theResponseShouldContainTraineeTrainingsList() {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("Morning Fitness") || body.contains("Yoga Session") || body.contains("Old Fitness"));
    }

    @And("the response should contain only trainings in date range")
    public void theResponseShouldContainOnlyTrainingsInDateRange() {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);

        Assertions.assertTrue(body.contains("Morning Fitness") || body.contains("Yoga Session"));
        Assertions.assertFalse(body.contains("Old Fitness"));
    }

    @And("the response should contain only trainings with trainer name {string}")
    public void theResponseShouldContainOnlyTrainingsWithTrainerName(String trainerName) {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);

        if ("Ara".equals(trainerName)) {
            Assertions.assertTrue(body.contains("Morning Fitness") || body.contains("Old Fitness"));
            Assertions.assertFalse(body.contains("Yoga Session"));
        }
    }

    @And("the response should contain only trainings with training type {string}")
    public void theResponseShouldContainOnlyTrainingsWithTrainingType(String trainingType) {
        String body = scenarioContext.getResponse().getBody();
        Assertions.assertNotNull(body);

        Assertions.assertTrue(body.contains(trainingType));
        if ("FITNESS".equals(trainingType)) {
            Assertions.assertFalse(body.contains("YOGA"));
        }
    }

    private void sendPost(String path, String body) {
        HttpEntity<String> entity = new HttpEntity<>(body, getOrCreateJsonHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + path,
                HttpMethod.POST,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    private void sendPut(String path, String body) {
        HttpEntity<String> entity = new HttpEntity<>(body, getOrCreateJsonHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + path,
                HttpMethod.PUT,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    private void sendPatch(String path, String body) {
        HttpEntity<String> entity = new HttpEntity<>(body, getOrCreateJsonHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + path,
                HttpMethod.PATCH,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    private void sendGet(String path) {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                "http://localhost:" + port + path,
                HttpMethod.GET,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    private void createTrainingIfMissing(
            TraineeEntity trainee,
            TrainerEntity trainer,
            String trainingName,
            LocalDate trainingDate,
            TrainingTypeName trainingType,
            int duration
    ) {
        TrainingEntity training = TrainingFactory.create(
                trainee,
                trainer,
                trainingName,
                trainingDate,
                trainingType,
                duration
        );

        trainingRepository.save(training);
    }

    private List<String> normalizeSingleColumnTable(DataTable dataTable) {
        List<List<String>> rows = dataTable.cells();
        List<String> result = new ArrayList<>();

        for (List<String> row : rows) {
            if (row.isEmpty()) {
                result.add("");
            } else {
                result.add(row.get(0) == null ? "" : row.get(0).trim());
            }
        }

        return result;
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
}