package com.example.gymyou.integration.stepdefs;

import com.example.gymyou.integration.context.ScenarioContext;
import com.example.gymyou.integration.helper.GymyouTestDataHelper;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.TrainingRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;
import org.springframework.boot.test.web.client.TestRestTemplate;

import java.time.LocalDate;

public class GymyouTrainerIntegrationSteps extends AbstractGymyouIntegrationSteps {
    private final GymyouTestDataHelper gymyouTestDataHelper;
    private final TrainingRepository trainingRepository;
    private final TrainerRepository trainerRepository;
    private final ObjectMapper objectMapper;

    public GymyouTrainerIntegrationSteps(
            TestRestTemplate restTemplate,
            ScenarioContext scenarioContext,
            GymyouTestDataHelper gymyouTestDataHelper,
            TrainingRepository trainingRepository,
            TrainerRepository trainerRepository,
            ObjectMapper objectMapper
    ) {
        super(restTemplate, scenarioContext);
        this.gymyouTestDataHelper = gymyouTestDataHelper;
        this.trainingRepository = trainingRepository;
        this.trainerRepository = trainerRepository;
        this.objectMapper = objectMapper;
    }

    @Given("a trainer exists with username {string}")
    public void aTrainerExistsWithUsername(String username) {
        gymyouTestDataHelper.ensureFitnessTrainerExists(username, true);
    }

    @Given("an active trainer exists with username {string}")
    public void anActiveTrainerExistsWithUsername(String username) {
        gymyouTestDataHelper.ensureFitnessTrainerExists(username, true);
    }

    @Given("an inactive trainer exists with username {string}")
    public void anInactiveTrainerExistsWithUsername(String username) {
        gymyouTestDataHelper.ensureFitnessTrainerExists(username, false);
    }

    @Given("a trainer exists with first name {string} and last name {string}")
    public void aTrainerExistsWithFirstNameAndLastName(String firstName, String lastName) {
        String username = String.format("%s.%s", gymyouTestDataHelper.capitalize(firstName), gymyouTestDataHelper.capitalize(lastName));
        gymyouTestDataHelper.ensureTrainerExists(username, firstName, lastName, TrainingTypeName.FITNESS, true);
    }

    @Given("trainer trainings exist for trainer {string}")
    public void trainerTrainingsExistForTrainer(String trainerUsername) {
        TrainerEntity trainer = gymyouTestDataHelper.ensureFitnessTrainerExists(trainerUsername, true);
        TraineeEntity george = gymyouTestDataHelper.ensureTraineeExists("George.Simon", "George", "Simon", true);
        TraineeEntity david = gymyouTestDataHelper.ensureTraineeExists("David.Jones", "David", "Jones", true);

        createTraining(trainer, george, "March Fitness", LocalDate.of(2025, 3, 5), TrainingTypeName.FITNESS, 60);
        createTraining(trainer, george, "Late March Fitness", LocalDate.of(2025, 3, 20), TrainingTypeName.FITNESS, 45);
        createTraining(trainer, david, "Old Fitness", LocalDate.of(2025, 2, 10), TrainingTypeName.FITNESS, 30);
    }

    @When("the client requests trainer profile for username {string}")
    public void theClientRequestsTrainerProfileForUsername(String username) {
        sendGet(String.format("/api/trainers/%s", username));
    }

    @When("the client sends a valid trainer update request for username {string}")
    public void theClientSendsAValidTrainerUpdateRequestForUsername(String username) {
        String body = """
                {
                  "firstName": "Ara",
                  "lastName": "Simon",
                  "specialization": "RESISTANCE",
                  "active": false
                }
                """;

        sendPut(String.format("/api/trainers/%s", username), body);
    }

    @When("the client sends an invalid trainer update request for username {string}")
    public void theClientSendsAnInvalidTrainerUpdateRequestForUsername(String username) {
        String body = """
                {
                  "firstName": "",
                  "lastName": "",
                  "specialization": null,
                  "active": true
                }
                """;

        sendPut(String.format("/api/trainers/%s", username), body);
    }

    @When("the client sends activation request with active {string} for trainer {string}")
    public void theClientSendsActivationRequestWithActiveForTrainer(String active, String username) {
        String body = """
                {
                  "active": %s
                }
                """.formatted(active);

        sendPatch(String.format("/api/trainers/%s/activation", username), body);
    }

    @When("the client sends a valid trainer registration request")
    public void theClientSendsAValidTrainerRegistrationRequest() {
        String body = """
                {
                  "firstName": "Ara",
                  "lastName": "Simon",
                  "specialization": "FITNESS"
                }
                """;

        sendPost("/api/trainers/registration", body);
    }

    @When("the client sends an invalid trainer registration request")
    public void theClientSendsAnInvalidTrainerRegistrationRequest() {
        String body = """
                {
                  "firstName": "",
                  "lastName": "",
                  "specialization": null
                }
                """;

        sendPost("/api/trainers/registration", body);
    }

    @When("the client sends a valid trainer registration request for first name {string} and last name {string}")
    public void theClientSendsAValidTrainerRegistrationRequestForFirstNameAndLastName(String firstName, String lastName) {
        String body = """
                {
                  "firstName": "%s",
                  "lastName": "%s",
                  "specialization": "FITNESS"
                }
                """.formatted(firstName, lastName);

        sendPost("/api/trainers/registration", body);
    }

    @When("the client requests trainings for trainer {string} without filters")
    public void theClientRequestsTrainingsForTrainerWithoutFilters(String trainerUsername) {
        sendGet(String.format("/api/trainers/%s/trainings", trainerUsername));
    }

    @When("the client requests trainings for trainer {string} from {string} to {string}")
    public void theClientRequestsTrainingsForTrainerFromTo(String trainerUsername, String fromDate, String toDate) {
        sendGet(String.format("/api/trainers/%s/trainings?from=%s&to=%s", trainerUsername, fromDate, toDate));
    }

    @When("the client requests trainings for trainer {string} with trainee name {string}")
    public void theClientRequestsTrainingsForTrainerWithTraineeName(String trainerUsername, String traineeName) {
        sendGet(String.format("/api/trainers/%s/trainings?traineeName=%s", trainerUsername, traineeName));
    }

    @When("the client requests trainings for trainer {string} with invalid from date")
    public void theClientRequestsTrainingsForTrainerWithInvalidFromDate(String trainerUsername) {
        sendGet(String.format("/api/trainers/%s/trainings?from=invalid-date", trainerUsername));
    }

    @And("the response should contain trainer profile data")
    public void theResponseShouldContainTrainerUsername() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("Ara"));
        Assertions.assertTrue(body.contains("Simon"));
        Assertions.assertTrue(body.contains("FITNESS"));
        Assertions.assertTrue(body.contains("true"));
    }

    @And("the response should contain updated trainer data for username {string}")
    public void theResponseShouldContainUpdatedTrainerDataForUsername(String username) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("RESISTANCE"));
        Assertions.assertTrue(body.contains("false"));
        Assertions.assertTrue(body.contains(username));
    }

    @And("the trainer registration response should contain username and password")
    public void theTrainerRegistrationResponseShouldContainUsernameAndPassword() throws Exception {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        Assertions.assertTrue(root.hasNonNull("username"));
        Assertions.assertTrue(root.hasNonNull("password"));
        Assertions.assertFalse(root.get("username").asText().isBlank());
        Assertions.assertFalse(root.get("password").asText().isBlank());
    }

    @And("the trainer registration response should contain generated unique username")
    public void theTrainerRegistrationResponseShouldContainGeneratedUniqueUsername() throws Exception {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        String username = root.get("username").asText();

        Assertions.assertTrue(username.startsWith("Ara.Simon"));
    }

    @And("the response should contain trainer trainings list")
    public void theResponseShouldContainTrainerTrainingsList() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("March Fitness"));
        Assertions.assertTrue(body.contains("Late March Fitness"));
        Assertions.assertTrue(body.contains("Old Fitness"));
    }

    @And("the response should contain only trainer trainings in date range")
    public void theResponseShouldContainOnlyTrainerTrainingsInDateRange() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("March Fitness"));
        Assertions.assertTrue(body.contains("Late March Fitness"));
        Assertions.assertFalse(body.contains("Old Fitness"));
    }

    @And("the response should contain only trainings with trainee name {string}")
    public void theResponseShouldContainOnlyTrainingsWithTraineeName(String traineeName) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        if ("George".equals(traineeName)) {
            Assertions.assertTrue(body.contains("March Fitness"));
            Assertions.assertTrue(body.contains("Late March Fitness"));
            Assertions.assertFalse(body.contains("Old Fitness"));
        }
    }

    @And("the trainer {string} should be updated in the database")
    public void theTrainerShouldBeUpdatedInTheDatabase(String username) {
        TrainerEntity trainer = trainerRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError(String.format("Trainer not found: %s", username)));

        Assertions.assertEquals("Ara", trainer.getFirstName());
        Assertions.assertEquals("Simon", trainer.getLastName());
        Assertions.assertEquals(TrainingTypeName.RESISTANCE, trainer.getSpecialization());
        Assertions.assertFalse(trainer.isActive());
    }

    @And("trainer {string} should be active in the database")
    public void trainerShouldBeActiveInTheDatabase(String username) {
        TrainerEntity trainer = trainerRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError(String.format("Trainer not found: %s", username)));
        Assertions.assertTrue(trainer.isActive());
    }

    @And("trainer {string} should be inactive in the database")
    public void trainerShouldBeInactiveInTheDatabase(String username) {
        TrainerEntity trainer = trainerRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError(String.format("Trainer not found: %s", username)));
        Assertions.assertFalse(trainer.isActive());
    }

    @And("the registered trainer should exist in the database")
    public void theRegisteredTrainerShouldExistInTheDatabase() throws Exception {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        String username = root.get("username").asText();
        String password = root.get("password").asText();

        scenarioContext.setRegisteredUsername(username);
        scenarioContext.setRegisteredPassword(password);

        TrainerEntity trainer = trainerRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError(String.format("Registered trainer not found: %s", username)));

        Assertions.assertEquals(username, trainer.getUsername());
        Assertions.assertNotNull(trainer.getPassword());
        Assertions.assertFalse(trainer.getPassword().isBlank());
    }

    @And("the response should contain empty trainings list for trainer")
    public void theResponseShouldContainEmptyTrainingsListForTrainer() throws Exception {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        String compact = root.toString();

        Assertions.assertTrue(
                compact.contains("[]"),
                String.format("Expected empty trainings list but got: %s", compact)
        );
    }

    @And("the response should contain empty trainings list")
    public void theResponseShouldContainEmptyTrainingsList() throws Exception {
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
            TrainerEntity trainer,
            TraineeEntity trainee,
            String trainingName,
            LocalDate trainingDate,
            TrainingTypeName trainingType,
            int duration
    ) {
        TrainingEntity training = new TrainingEntity();
        training.setTrainer(trainer);
        training.setTrainee(trainee);
        training.setTrainingName(trainingName);
        training.setTrainingDate(trainingDate);
        training.setTrainingType(trainingType);
        training.setTrainingDuration(duration);

        trainingRepository.save(training);
    }
}