package com.example.gymyou.component.controller.trainer.stepdefs;

import com.example.gymyou.component.controller.trainer.TrainerControllerScenarioContext;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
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
import org.mockito.ArgumentMatchers;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor
public class TrainerComponentSteps {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate;
    private final TrainerControllerScenarioContext scenarioContext;
    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final JwtService jwtService;
    private final GymyouUserDetailsService gymyouUserDetailsService;
    private final ObjectMapper objectMapper;

    @Given("an authenticated user {string}")
    public void anAuthenticatedUser(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer trainer-component-token");
        scenarioContext.setHeaders(headers);

        UserDetails user = User.withUsername(username)
                .password("ignored")
                .authorities("ROLE_TRAINER")
                .build();

        when(jwtService.extractToken(ArgumentMatchers.any())).thenReturn("trainer-component-token");
        when(jwtService.extractUsername("trainer-component-token")).thenReturn(username);
        when(jwtService.isTokenValid(
                ArgumentMatchers.eq("trainer-component-token"),
                ArgumentMatchers.any(UserDetails.class)
        )).thenReturn(true);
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

    @Given("a trainer exists with username {string}")
    public void aTrainerExistsWithUsername(String username) {
        scenarioContext.setUsername(username);
        scenarioContext.setActive(true);

        when(trainerService.getTrainerByUsername(username)).thenReturn(buildTrainer(
                username,
                "Ara",
                "Simon",
                true,
                TrainingTypeName.FITNESS
        ));
    }

    @Given("an inactive trainer exists with username {string}")
    public void anInactiveTrainerExistsWithUsername(String username) {
        scenarioContext.setUsername(username);
        scenarioContext.setActive(false);

        when(trainerService.getTrainerByUsername(username)).thenReturn(buildTrainer(
                username,
                "Ara",
                "Simon",
                false,
                TrainingTypeName.FITNESS
        ));
    }

    @Given("an active trainer exists with username {string}")
    public void anActiveTrainerExistsWithUsername(String username) {
        scenarioContext.setUsername(username);
        scenarioContext.setActive(true);

        when(trainerService.getTrainerByUsername(username)).thenReturn(buildTrainer(
                username,
                "Ara",
                "Simon",
                true,
                TrainingTypeName.FITNESS
        ));
    }

    @Given("a trainer exists with first name {string} and last name {string}")
    public void aTrainerExistsWithFirstNameAndLastName(String firstName, String lastName) {
        String username = String.format("%s.%s", firstName, lastName);

        when(trainerService.getTrainerByUsername(username)).thenReturn(buildTrainer(
                username,
                firstName,
                lastName,
                true,
                TrainingTypeName.FITNESS
        ));
    }

    @When("the client requests trainer profile for username {string}")
    public void theClientRequestsTrainerProfileForUsername(String username) {
        if ("Unknown.User".equals(username)) {
            when(trainerService.getTrainerByUsername(username))
                    .thenThrow(new TrainerNotFoundException("Trainer not found"));
        }

        sendGet(String.format("/api/trainers/%s", username));
    }

    @When("the client sends a valid trainer update request for username {string}")
    public void theClientSendsAValidTrainerUpdateRequestForUsername(String username) {
        String body = """
                {
                  "firstName": "Ara",
                  "lastName": "Simon",
                  "specialization": "YOGA",
                  "active": true
                }
                """;

        if ("Unknown.User".equals(username)) {
            when(trainerService.update(
                    ArgumentMatchers.eq(username),
                    ArgumentMatchers.eq(TrainingTypeName.YOGA),
                    ArgumentMatchers.eq(true)
            )).thenThrow(new TrainerNotFoundException("Trainer not found"));
        } else {
            when(trainerService.update(
                    ArgumentMatchers.eq(username),
                    ArgumentMatchers.eq(TrainingTypeName.YOGA),
                    ArgumentMatchers.eq(true)
            )).thenReturn(buildTrainer(
                    username,
                    "Ara",
                    "Simon",
                    true,
                    TrainingTypeName.YOGA
            ));
        }

        sendPut(String.format("/api/trainers/%s", username), body);
    }

    @When("the client sends an invalid trainer update request for username {string}")
    public void theClientSendsAnInvalidTrainerUpdateRequestForUsername(String username) {
        String body = """
                {
                  "firstName": "",
                  "lastName": "",
                  "specialization": "INVALID_TYPE",
                  "active": true
                }
                """;

        sendPut(String.format("/api/trainers/%s", username), body);
    }

    @And("the response should contain trainer profile data")
    public void theResponseShouldContainTrainerProfileData() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("Ara"));
        Assertions.assertTrue(body.contains("Simon"));
    }

    @And("the response should contain updated trainer data for username {string}")
    public void theResponseShouldContainUpdatedTrainerDataForUsername(String username) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains(username));
        Assertions.assertTrue(body.contains("YOGA"));
    }

    @When("the client sends activation request with active {string} for trainer {string}")
    public void theClientSendsActivationRequestWithActiveForTrainer(String active, String username) {
        boolean activeFlag = Boolean.parseBoolean(active);

        String body = """
                {
                  "active": %s
                }
                """.formatted(activeFlag);

        if (activeFlag) {
            if (scenarioContext.isActive()) {
                doThrow(new IllegalArgumentException("Trainer already active"))
                        .when(trainerService)
                        .activate(username);
            } else {
                doNothing().when(trainerService).activate(username);
            }
        } else {
            if (!scenarioContext.isActive()) {
                doThrow(new IllegalArgumentException("Trainer already inactive"))
                        .when(trainerService)
                        .deactivate(username);
            } else {
                doNothing().when(trainerService).deactivate(username);
            }
        }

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

        when(trainerService.create(
                ArgumentMatchers.eq("Ara"),
                ArgumentMatchers.eq("Simon"),
                ArgumentMatchers.eq(TrainingTypeName.FITNESS)
        )).thenReturn(buildTrainer(
                "Ara.Simon",
                "Ara",
                "Simon",
                true,
                TrainingTypeName.FITNESS
        ));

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

        when(trainerService.create(
                ArgumentMatchers.eq(firstName),
                ArgumentMatchers.eq(lastName),
                ArgumentMatchers.eq(TrainingTypeName.FITNESS)
        )).thenReturn(buildTrainer(
                String.format("%s.%s1", firstName, lastName),
                firstName,
                lastName,
                true,
                TrainingTypeName.FITNESS
        ));

        sendPost("/api/trainers/registration", body);
    }

    @When("the client sends an invalid trainer registration request")
    public void theClientSendsAnInvalidTrainerRegistrationRequest() {
        String body = """
                {
                  "firstName": "",
                  "lastName": "Simon",
                  "specialization": "FITNESS"
                }
                """;

        sendPost("/api/trainers/registration", body);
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
        Assertions.assertNotEquals("Ara.Simon", username);
    }

    @Given("trainer trainings exist for trainer {string}")
    public void trainerTrainingsExistForTrainer(String trainerUsername) {
        scenarioContext.setUsername(trainerUsername);

        List<Training> trainings = List.of(
                buildTraining(
                        1L,
                        101L,
                        201L,
                        "Morning Fitness",
                        TrainingTypeName.FITNESS,
                        LocalDate.of(2025, 3, 5),
                        60,
                        "Ara",
                        "George"
                ),
                buildTraining(
                        2L,
                        102L,
                        201L,
                        "Evening Cardio",
                        TrainingTypeName.STRETCHING,
                        LocalDate.of(2025, 3, 20),
                        45,
                        "Ara",
                        "John"
                ),
                buildTraining(
                        3L,
                        103L,
                        201L,
                        "Old Session",
                        TrainingTypeName.FITNESS,
                        LocalDate.of(2025, 2, 10),
                        30,
                        "Ara",
                        "George"
                )
        );

        scenarioContext.setTrainerTrainings(trainings);

        List<Training> dateRangeFiltered = trainings.stream()
                .filter(t -> !t.getTrainingDate().isBefore(LocalDate.of(2025, 3, 1)))
                .filter(t -> !t.getTrainingDate().isAfter(LocalDate.of(2025, 3, 31)))
                .toList();

        List<Training> traineeNameFiltered = trainings.stream()
                .filter(t -> t.getTraineeName() != null && t.getTraineeName().contains("George"))
                .toList();

        when(trainingService.findTrainerTrainings(
                ArgumentMatchers.eq(trainerUsername),
                ArgumentMatchers.argThat(filter ->
                        filter != null
                                && filter.fromDate() == null
                                && filter.toDate() == null
                                && filter.traineeName() == null
                )
        )).thenReturn(trainings);

        when(trainingService.findTrainerTrainings(
                ArgumentMatchers.eq(trainerUsername),
                ArgumentMatchers.argThat(filter ->
                        filter != null
                                && LocalDate.of(2025, 3, 1).equals(filter.fromDate())
                                && LocalDate.of(2025, 3, 31).equals(filter.toDate())
                                && filter.traineeName() == null
                )
        )).thenReturn(dateRangeFiltered);

        when(trainingService.findTrainerTrainings(
                ArgumentMatchers.eq(trainerUsername),
                ArgumentMatchers.argThat(filter ->
                        filter != null
                                && filter.fromDate() == null
                                && filter.toDate() == null
                                && "George".equals(filter.traineeName())
                )
        )).thenReturn(traineeNameFiltered);
    }

    @When("the client requests trainings for trainer {string} without filters")
    public void theClientRequestsTrainingsForTrainerWithoutFilters(String trainerUsername) {
        if ("Unknown.User".equals(trainerUsername)) {
            when(trainingService.findTrainerTrainings(
                    ArgumentMatchers.eq(trainerUsername),
                    ArgumentMatchers.argThat(filter ->
                            filter != null
                                    && filter.fromDate() == null
                                    && filter.toDate() == null
                                    && filter.traineeName() == null
                    )
            )).thenReturn(List.of());
        }

        sendGet(String.format("/api/trainers/%s/trainings", trainerUsername));
    }

    @When("the client requests trainings for trainer {string} from {string} to {string}")
    public void theClientRequestsTrainingsForTrainerFromTo(String trainerUsername, String from, String to) {
        sendGet(String.format("/api/trainers/%s/trainings?from=%s&to=%s", trainerUsername, from, to));
    }

    @When("the client requests trainings for trainer {string} with trainee name {string}")
    public void theClientRequestsTrainingsForTrainerWithTraineeName(String trainerUsername, String traineeName) {
        sendGet(String.format("/api/trainers/%s/trainings?traineeName=%s", trainerUsername, traineeName));
    }

    @When("the client requests trainings for trainer {string} with invalid from date")
    public void theClientRequestsTrainingsForTrainerWithInvalidFromDate(String trainerUsername) {
        sendGet(String.format("/api/trainers/%s/trainings?from=invalid-date", trainerUsername));
    }

    @And("the response should contain trainer trainings list")
    public void theResponseShouldContainTrainerTrainingsList() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("Morning Fitness"));
        Assertions.assertTrue(body.contains("Evening Cardio"));
        Assertions.assertTrue(body.contains("Old Session"));
    }

    @And("the response should contain only trainer trainings in date range")
    public void theResponseShouldContainOnlyTrainerTrainingsInDateRange() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("Morning Fitness"));
        Assertions.assertTrue(body.contains("Evening Cardio"));
        Assertions.assertFalse(body.contains("Old Session"));
    }

    @And("the response should contain only trainings with trainee name {string}")
    public void theResponseShouldContainOnlyTrainingsWithTraineeName(String traineeName) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        if ("George".equals(traineeName)) {
            Assertions.assertTrue(body.contains("Morning Fitness"));
            Assertions.assertTrue(body.contains("Old Session"));
            Assertions.assertFalse(body.contains("Evening Cardio"));
        }
    }

    @And("the response should contain empty trainings list")
    public void theResponseShouldContainEmptyTrainingsList() throws Exception {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        JsonNode root = objectMapper.readTree(body);
        Assertions.assertTrue(root.isArray(), "Expected JSON array");
        Assertions.assertEquals(0, root.size(), "Expected empty trainings list");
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

    private Training buildTraining(
            Long id,
            Long traineeId,
            Long trainerId,
            String trainingName,
            TrainingTypeName trainingType,
            LocalDate trainingDate,
            Integer trainingDurationMinutes,
            String trainerName,
            String traineeName
    ) {
        Training training = new Training();
        training.setId(id);
        training.setTraineeId(traineeId);
        training.setTrainerId(trainerId);
        training.setTrainingName(trainingName);
        training.setTrainingType(trainingType);
        training.setTrainingDate(trainingDate);
        training.setTrainingDurationMinutes(trainingDurationMinutes);
        training.setTrainerName(trainerName);
        training.setTraineeName(traineeName);
        return training;
    }

    private void sendGet(String path) {
        HttpEntity<Void> entity = new HttpEntity<>(scenarioContext.getHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.GET,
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

    private void sendPut(String path, String body) {
        HttpEntity<String> entity = new HttpEntity<>(body, getOrCreateJsonHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.PUT,
                entity,
                String.class
        );
        scenarioContext.setResponse(response);
    }

    private void sendPatch(String path, String body) {
        HttpEntity<String> entity = new HttpEntity<>(body, getOrCreateJsonHeaders());
        ResponseEntity<String> response = restTemplate.exchange(
                buildUrl(path),
                HttpMethod.PATCH,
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