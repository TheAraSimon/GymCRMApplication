package com.example.gymyou.integration.stepdefs;

import com.example.gymyou.integration.context.ScenarioContext;
import com.example.gymyou.integration.helper.GymyouTestDataHelper;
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
import org.springframework.boot.test.web.client.TestRestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class GymyouTraineeIntegrationSteps extends AbstractGymyouIntegrationSteps {
    private final GymyouTestDataHelper gymyouTestDataHelper;
    private final TraineeRepository traineeRepository;
    private final TrainingRepository trainingRepository;
    private final ObjectMapper objectMapper;

    public GymyouTraineeIntegrationSteps(
            TestRestTemplate restTemplate,
            ScenarioContext scenarioContext,
            GymyouTestDataHelper gymyouTestDataHelper,
            TraineeRepository traineeRepository,
            TrainingRepository trainingRepository,
            ObjectMapper objectMapper
    ) {
        super(restTemplate, scenarioContext);
        this.gymyouTestDataHelper = gymyouTestDataHelper;
        this.traineeRepository = traineeRepository;
        this.trainingRepository = trainingRepository;
        this.objectMapper = objectMapper;
    }

    @Given("a trainee exists with username {string}")
    public void aTraineeExistsWithUsername(String username) {
        gymyouTestDataHelper.ensureTraineeExists(
                username,
                gymyouTestDataHelper.extractFirstName(username),
                gymyouTestDataHelper.extractLastName(username),
                true
        );
    }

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
        String username = String.format("%s.%s", gymyouTestDataHelper.capitalize(firstName), gymyouTestDataHelper.capitalize(lastName));
        gymyouTestDataHelper.ensureTraineeExists(username, firstName, lastName, true);
    }

    @When("the client requests trainee profile for username {string}")
    public void theClientRequestsTraineeProfileForUsername(String username) {
        sendGet(String.format("/api/trainees/%s", username));
    }

    @And("the response should contain trainee profile data")
    public void theResponseShouldContainTraineeProfileData() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("George"));
        Assertions.assertTrue(body.contains("Simon"));
    }

    @And("the response should contain trainee username {string}")
    public void theResponseShouldContainTraineeUsername(String username) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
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

        sendPut(String.format("/api/trainees/%s", username), body);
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

        sendPut(String.format("/api/trainees/%s", username), body);
    }

    @And("the response should contain updated trainee data for username {string}")
    public void theResponseShouldContainUpdatedTraineeDataForUsername(String username) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("Updated address"));
        Assertions.assertTrue(body.contains(username));
    }

    @When("the client deletes trainee profile for username {string}")
    public void theClientDeletesTraineeProfileForUsername(String username) {
        sendDelete(String.format("/api/trainees/%s", username));
    }

    @When("the client sends activation request with active {string} for trainee {string}")
    public void theClientSendsActivationRequestWithActiveForTrainee(String active, String username) {
        String body = """
                {
                  "active": %s
                }
                """.formatted(active);

        sendPatch(String.format("/api/trainees/%s/activation", username), body);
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
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        Assertions.assertTrue(root.hasNonNull("username"));
        Assertions.assertTrue(root.hasNonNull("password"));
        Assertions.assertFalse(root.get("username").asText().isBlank());
        Assertions.assertFalse(root.get("password").asText().isBlank());
    }

    @And("the trainee registration response should contain generated unique username")
    public void theTraineeRegistrationResponseShouldContainGeneratedUniqueUsername() throws Exception {
        String body = getResponseBody();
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
        sendGet(String.format("/api/trainees/%s/trainers/not-assigned", traineeUsername));
    }

    @And("the response should contain not assigned trainers")
    public void theResponseShouldContainNotAssignedTrainers() {
        String body = getResponseBody();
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
                .map(u -> String.format("\"%s\"", u))
                .collect(Collectors.joining(","));

        String body = """
                {
                  "trainerUsernames": [%s]
                }
                """.formatted(usernamesJson);

        sendPut(String.format("/api/trainees/%s/trainers", traineeUsername), body);
    }

    @And("the response should contain assigned trainers")
    public void theResponseShouldContainAssignedTrainers(DataTable dataTable) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        for (String username : normalizeSingleColumnTable(dataTable)) {
            if (!username.isBlank()) {
                Assertions.assertTrue(body.contains(username), String.format("Body should contain trainer %s", username));
            }
        }
    }

    @And("the response should contain no assigned trainers")
    public void theResponseShouldContainNoAssignedTrainers() throws Exception {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        String compact = root.toString();

        Assertions.assertTrue(
                compact.contains("[]") ||
                        compact.contains("\"trainers\":[]") ||
                        compact.contains("\"trainerProfileSummaryResponseSet\":[]"),
                String.format("Expected empty assigned trainers list but got: %s", compact)
        );
    }

    @Given("trainee trainings exist for trainee {string}")
    public void traineeTrainingsExistForTrainee(String traineeUsername) {
        TraineeEntity trainee = gymyouTestDataHelper.ensureTraineeExists(traineeUsername, true);
        TrainerEntity ara = gymyouTestDataHelper.ensureFitnessTrainerExists("Ara.Simon", true);
        TrainerEntity john = gymyouTestDataHelper.ensureTrainerExists("John.Doe", "John", "Doe", TrainingTypeName.YOGA, true);

        createTraining(trainee, ara, "Morning Fitness", LocalDate.of(2025, 3, 5), TrainingTypeName.FITNESS, 60);
        createTraining(trainee, john, "Yoga Session", LocalDate.of(2025, 3, 20), TrainingTypeName.YOGA, 45);
        createTraining(trainee, ara, "Old Fitness", LocalDate.of(2025, 2, 10), TrainingTypeName.FITNESS, 30);
    }

    @When("the client requests trainings for trainee {string} without filters")
    public void theClientRequestsTrainingsForTraineeWithoutFilters(String traineeUsername) {
        sendGet(String.format("/api/trainees/%s/trainings", traineeUsername));
    }

    @When("the client requests trainings for trainee {string} from {string} to {string}")
    public void theClientRequestsTrainingsForTraineeFromTo(String traineeUsername, String from, String to) {
        sendGet(String.format("/api/trainees/%s/trainings?from=%s&to=%s", traineeUsername, from, to));
    }

    @When("the client requests trainings for trainee {string} with trainer name {string}")
    public void theClientRequestsTrainingsForTraineeWithTrainerName(String traineeUsername, String trainerName) {
        sendGet(String.format("/api/trainees/%s/trainings?trainerName=%s", traineeUsername, trainerName));
    }

    @When("the client requests trainings for trainee {string} with training type {string}")
    public void theClientRequestsTrainingsForTraineeWithTrainingType(String traineeUsername, String trainingType) {
        sendGet(String.format("/api/trainees/%s/trainings?trainingType=%s", traineeUsername, trainingType));
    }

    @When("the client requests trainings for trainee {string} with invalid from date")
    public void theClientRequestsTrainingsForTraineeWithInvalidFromDate(String traineeUsername) {
        sendGet(String.format("/api/trainees/%s/trainings?from=invalid-date", traineeUsername));
    }

    @When("the client requests trainings for trainee {string} with invalid training type")
    public void theClientRequestsTrainingsForTraineeWithInvalidTrainingType(String traineeUsername) {
        sendGet(String.format("/api/trainees/%s/trainings?trainingType=INVALID_TYPE", traineeUsername));
    }

    @And("the response should contain trainee trainings list")
    public void theResponseShouldContainTraineeTrainingsList() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("Morning Fitness"));
        Assertions.assertTrue(body.contains("Yoga Session"));
        Assertions.assertTrue(body.contains("Old Fitness"));
    }

    @And("the response should contain only trainee trainings in date range")
    public void theResponseShouldContainOnlyTrainingsInDateRange() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        Assertions.assertTrue(body.contains("Morning Fitness"));
        Assertions.assertTrue(body.contains("Yoga Session"));
        Assertions.assertFalse(body.contains("Old Fitness"));
    }

    @And("the response should contain only trainings with trainer name {string}")
    public void theResponseShouldContainOnlyTrainingsWithTrainerName(String trainerName) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        if ("Ara".equals(trainerName)) {
            Assertions.assertTrue(body.contains("Morning Fitness"));
            Assertions.assertTrue(body.contains("Old Fitness"));
            Assertions.assertFalse(body.contains("Yoga Session"));
        }
    }

    @And("the response should contain only trainings with training type {string}")
    public void theResponseShouldContainOnlyTrainingsWithTrainingType(String trainingType) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        Assertions.assertTrue(body.contains(trainingType));
        if ("FITNESS".equals(trainingType)) {
            Assertions.assertFalse(body.contains("YOGA"));
        }
    }

    @And("the trainee {string} should be updated in the database")
    public void theTraineeShouldBeUpdatedInTheDatabase(String username) {
        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError(String.format("Trainee not found: %s", username)));

        Assertions.assertEquals("George", trainee.getFirstName());
        Assertions.assertEquals("Simon", trainee.getLastName());
        Assertions.assertEquals("Updated address", trainee.getAddress());
        Assertions.assertTrue(trainee.isActive());
    }

    @And("trainee {string} should not exist in the database")
    public void traineeShouldNotExistInTheDatabase(String username) {
        Assertions.assertTrue(
                traineeRepository.findByUsername(username).isEmpty(),
                String.format("Trainee should be deleted: %s", username)
        );
    }

    @And("trainee {string} should be active in the database")
    public void traineeShouldBeActiveInTheDatabase(String username) {
        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError(String.format("Trainee not found: %s", username)));
        Assertions.assertTrue(trainee.isActive());
    }

    @And("trainee {string} should be inactive in the database")
    public void traineeShouldBeInactiveInTheDatabase(String username) {
        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError(String.format("Trainee not found: %s", username)));
        Assertions.assertFalse(trainee.isActive());
    }

    @And("the registered trainee should exist in the database")
    public void theRegisteredTraineeShouldExistInTheDatabase() throws Exception {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        String username = root.get("username").asText();
        String password = root.get("password").asText();

        scenarioContext.setRegisteredUsername(username);
        scenarioContext.setRegisteredPassword(password);

        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError(String.format("Registered trainee not found: %s", username)));

        Assertions.assertEquals(username, trainee.getUsername());
        Assertions.assertNotNull(trainee.getPassword());
        Assertions.assertFalse(trainee.getPassword().isBlank());
    }

    @And("trainee {string} should have assigned trainers in the database")
    public void traineeShouldHaveAssignedTrainersInTheDatabase(String traineeUsername, DataTable dataTable) {
        TraineeEntity trainee = traineeRepository.findWithTrainersByUsername(traineeUsername)
                .orElseThrow(() -> new AssertionError(String.format("Trainee not found: %s", traineeUsername)));

        List<String> actual = trainee.getTrainers().stream()
                .map(TrainerEntity::getUsername)
                .sorted()
                .toList();

        List<String> expected = normalizeSingleColumnTable(dataTable).stream()
                .filter(s -> !s.isBlank())
                .sorted()
                .toList();

        Assertions.assertEquals(expected, actual);
    }

    @And("trainee {string} should have no assigned trainers in the database")
    public void traineeShouldHaveNoAssignedTrainersInTheDatabase(String traineeUsername) {
        TraineeEntity trainee = traineeRepository.findWithTrainersByUsername(traineeUsername)
                .orElseThrow(() -> new AssertionError(String.format("Trainee not found: %s", traineeUsername)));

        Assertions.assertTrue(trainee.getTrainers().isEmpty(), "Expected no assigned trainers");
    }

    @And("the response should contain empty trainings list for trainee")
    public void theResponseShouldContainEmptyTrainingsListForTrainee() throws Exception {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        String compact = root.toString();

        Assertions.assertTrue(
                compact.contains("[]"),
                String.format("Expected empty trainings list but got: %s", compact)
        );
    }

    private void createTraining(
            TraineeEntity trainee,
            TrainerEntity trainer,
            String trainingName,
            LocalDate trainingDate,
            TrainingTypeName trainingType,
            int durationMinutes
    ) {
        TrainingEntity training = new TrainingEntity();

        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingName(trainingName);
        training.setTrainingDate(trainingDate);
        training.setTrainingType(trainingType);
        training.setTrainingDuration(durationMinutes);

        trainingRepository.save(training);
    }
}