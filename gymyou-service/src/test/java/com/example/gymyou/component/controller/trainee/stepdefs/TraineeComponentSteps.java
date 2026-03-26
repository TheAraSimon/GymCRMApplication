package com.example.gymyou.component.controller.trainee.stepdefs;

import com.example.gymyou.component.controller.trainee.TraineeControllerScenarioContext;
import com.example.gymyou.exception.TraineeNotFoundException;
import com.example.gymyou.exception.TrainerNotFoundException;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
import com.example.gymyou.service.trainee.TraineeService;
import com.example.gymyou.service.training.TrainingService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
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
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor
public class TraineeComponentSteps {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate;
    private final TraineeControllerScenarioContext scenarioContext;
    private final TrainingService trainingService;
    private final TraineeService traineeService;
    private final JwtService jwtService;
    private final GymyouUserDetailsService gymyouUserDetailsService;
    private final ObjectMapper objectMapper;

    @Given("an authenticated user {string}")
    public void anAuthenticatedUser(String username) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer trainee-component-token");
        scenarioContext.setHeaders(headers);

        UserDetails user = User.withUsername(username)
                .password("ignored")
                .authorities("ROLE_TRAINER")
                .build();

        when(jwtService.extractToken(ArgumentMatchers.any())).thenReturn("trainee-component-token");
        when(jwtService.extractUsername("trainee-component-token")).thenReturn(username);
        when(jwtService.isTokenValid(
                ArgumentMatchers.eq("trainee-component-token"),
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

    @Given("a trainee exists with username {string}")
    public void aTraineeExistsWithUsername(String username) {
        scenarioContext.setUsername(username);
        scenarioContext.setActive(true);

        when(traineeService.getTraineeByUsername(username)).thenReturn(buildTrainee(
                username,
                "George",
                "Simon",
                true,
                "Yerevan",
                LocalDate.of(2000, 1, 1)
        ));

        when(traineeService.getTraineesTrainersList(username)).thenReturn(Set.of());
        doNothing().when(traineeService).deleteByUsername(username);
    }

    @Given("an inactive trainee exists with username {string}")
    public void anInactiveTraineeExistsWithUsername(String username) {
        scenarioContext.setUsername(username);
        scenarioContext.setActive(false);

        when(traineeService.getTraineeByUsername(username)).thenReturn(buildTrainee(
                username,
                "George",
                "Simon",
                false,
                "Yerevan",
                LocalDate.of(2000, 1, 1)
        ));
    }

    @Given("an active trainee exists with username {string}")
    public void anActiveTraineeExistsWithUsername(String username) {
        scenarioContext.setUsername(username);
        scenarioContext.setActive(true);

        when(traineeService.getTraineeByUsername(username)).thenReturn(buildTrainee(
                username,
                "George",
                "Simon",
                true,
                "Yerevan",
                LocalDate.of(2000, 1, 1)
        ));
    }

    @Given("a trainee exists with first name {string} and last name {string}")
    public void aTraineeExistsWithFirstNameAndLastName(String firstName, String lastName) {
        String username = String.format("%s.%s", firstName, lastName);

        when(traineeService.getTraineeByUsername(username)).thenReturn(buildTrainee(
                username,
                firstName,
                lastName,
                true,
                "Yerevan",
                LocalDate.of(2000, 1, 1)
        ));
    }

    @When("the client requests trainee profile for username {string}")
    public void theClientRequestsTraineeProfileForUsername(String username) {
        if ("Unknown.User".equals(username)) {
            when(traineeService.getTraineeByUsername(username))
                    .thenThrow(new TraineeNotFoundException("Trainee not found"));
        }

        sendGet(String.format("/api/trainees/%s", username));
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

        if ("Unknown.User".equals(username)) {
            when(traineeService.update(
                    ArgumentMatchers.eq(username),
                    ArgumentMatchers.eq(LocalDate.of(1999, 5, 10)),
                    ArgumentMatchers.eq("Updated address"),
                    ArgumentMatchers.eq(true)
            )).thenThrow(new TraineeNotFoundException("Trainee not found"));
        } else {
            when(traineeService.update(
                    ArgumentMatchers.eq(username),
                    ArgumentMatchers.eq(LocalDate.of(1999, 5, 10)),
                    ArgumentMatchers.eq("Updated address"),
                    ArgumentMatchers.eq(true)
            )).thenReturn(buildTrainee(
                    username,
                    "George",
                    "Simon",
                    true,
                    "Updated address",
                    LocalDate.of(1999, 5, 10)
            ));
        }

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

    @When("the client deletes trainee profile for username {string}")
    public void theClientDeletesTraineeProfileForUsername(String username) {
        if ("Unknown.User".equals(username)) {
            doThrow(new TraineeNotFoundException("Trainee not found"))
                    .when(traineeService)
                    .deleteByUsername(username);
        } else {
            doNothing().when(traineeService).deleteByUsername(username);
        }

        sendDelete(String.format("/api/trainees/%s", username));
    }

    @When("the client sends activation request with active {string} for trainee {string}")
    public void theClientSendsActivationRequestWithActiveForTrainee(String active, String username) {
        boolean activeFlag = Boolean.parseBoolean(active);

        String body = """
                {
                  "active": %s
                }
                """.formatted(activeFlag);

        if (activeFlag) {
            if (scenarioContext.isActive()) {
                doThrow(new IllegalArgumentException("Trainee already active"))
                        .when(traineeService)
                        .activate(username);
            } else {
                doNothing().when(traineeService).activate(username);
            }
        } else {
            if (!scenarioContext.isActive()) {
                doThrow(new IllegalArgumentException("Trainee already inactive"))
                        .when(traineeService)
                        .deactivate(username);
            } else {
                doNothing().when(traineeService).deactivate(username);
            }
        }

        sendPatch(String.format("/api/trainees/%s/activation", username), body);
    }

    @And("the response should contain trainee profile data")
    public void theResponseShouldContainTraineeProfileData() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("George"));
        Assertions.assertTrue(body.contains("Simon"));
    }

    @And("the response should contain updated trainee data for username {string}")
    public void theResponseShouldContainUpdatedTraineeDataForUsername(String username) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains(username));
        Assertions.assertTrue(body.contains("Updated address"));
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

        when(traineeService.create(
                ArgumentMatchers.eq("George"),
                ArgumentMatchers.eq("Simon"),
                ArgumentMatchers.eq(LocalDate.of(2000, 1, 1)),
                ArgumentMatchers.eq("Yerevan")
        )).thenReturn(buildTrainee(
                "George.Simon",
                "George",
                "Simon",
                true,
                "Yerevan",
                LocalDate.of(2000, 1, 1)
        ));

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

        when(traineeService.create(
                ArgumentMatchers.eq(firstName),
                ArgumentMatchers.eq(lastName),
                ArgumentMatchers.eq(LocalDate.of(2000, 1, 1)),
                ArgumentMatchers.eq("Yerevan")
        )).thenReturn(buildTrainee(
                String.format("%s.%s1", firstName, lastName),
                firstName,
                lastName,
                true,
                "Yerevan",
                LocalDate.of(2000, 1, 1)
        ));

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
        when(traineeService.findNotAssignedTrainersToTrainee(traineeUsername)).thenReturn(List.of(
                buildTrainer("Ara.Simon", "Ara", "Simon", true, TrainingTypeName.FITNESS),
                buildTrainer("John.Doe", "John", "Doe", true, TrainingTypeName.YOGA)
        ));
    }

    @Given("trainers exist with usernames")
    public void trainersExistWithUsernames(DataTable dataTable) {
        List<String> usernames = normalizeSingleColumnTable(dataTable).stream()
                .filter(s -> !s.isBlank())
                .filter(s -> !"[empty]".equalsIgnoreCase(s))
                .toList();

        scenarioContext.setExistingTrainerUsernames(usernames);
    }

    @Given("trainee {string} has assigned trainers")
    public void traineeHasAssignedTrainers(String traineeUsername, DataTable dataTable) {
        List<String> usernames = normalizeSingleColumnTable(dataTable).stream()
                .filter(s -> !s.isBlank())
                .filter(s -> !"[empty]".equalsIgnoreCase(s))
                .toList();

        Set<Trainer> assigned = usernames.stream()
                .map(u -> buildTrainer(u, extractFirstName(u), extractLastName(u), true, TrainingTypeName.FITNESS))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        when(traineeService.getTraineesTrainersList(traineeUsername)).thenReturn(assigned);

        scenarioContext.setExistingTrainerUsernames(usernames);
    }

    @When("the client requests not assigned trainers for trainee {string}")
    public void theClientRequestsNotAssignedTrainersForTrainee(String traineeUsername) {
        sendGet(String.format("/api/trainees/%s/trainers/not-assigned", traineeUsername));
    }

    @When("the client updates trainers for trainee {string} with usernames")
    public void theClientUpdatesTrainersForTraineeWithUsernames(String traineeUsername, DataTable dataTable) {
        List<String> usernames = normalizeSingleColumnTable(dataTable).stream()
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .filter(s -> !"[empty]".equalsIgnoreCase(s))
                .toList();

        String usernamesJson = usernames.stream()
                .map(u -> String.format("\"%s\"", u))
                .collect(Collectors.joining(","));

        String body = """
                {
                  "trainerUsernames": [%s]
                }
                """.formatted(usernamesJson);

        List<String> existing = scenarioContext.getExistingTrainerUsernames();

        if ("Unknown.User".equals(traineeUsername)) {
            doThrow(new TraineeNotFoundException("Trainee not found"))
                    .when(traineeService)
                    .updateTrainersOfTrainee(
                            ArgumentMatchers.eq(traineeUsername),
                            ArgumentMatchers.eq(usernames)
                    );
        } else if (usernames.contains("Missing.Trainer")) {
            doThrow(new TrainerNotFoundException("Trainer not found"))
                    .when(traineeService)
                    .updateTrainersOfTrainee(
                            ArgumentMatchers.eq(traineeUsername),
                            ArgumentMatchers.eq(usernames)
                    );
        } else if (!usernames.isEmpty() && (existing == null || !existing.containsAll(usernames))) {
            doThrow(new TrainerNotFoundException("Trainer not found"))
                    .when(traineeService)
                    .updateTrainersOfTrainee(
                            ArgumentMatchers.eq(traineeUsername),
                            ArgumentMatchers.eq(usernames)
                    );
        } else {
            doNothing().when(traineeService)
                    .updateTrainersOfTrainee(
                            ArgumentMatchers.eq(traineeUsername),
                            ArgumentMatchers.eq(usernames)
                    );

            Set<Trainer> updated = usernames.stream()
                    .map(u -> buildTrainer(
                            u,
                            extractFirstName(u),
                            extractLastName(u),
                            true,
                            TrainingTypeName.FITNESS
                    ))
                    .collect(Collectors.toCollection(LinkedHashSet::new));

            when(traineeService.getTraineesTrainersList(traineeUsername)).thenReturn(updated);
        }

        sendPut(String.format("/api/trainees/%s/trainers", traineeUsername), body);
    }

    @And("the response should contain not assigned trainers")
    public void theResponseShouldContainNotAssignedTrainers() {
        String body = getResponseBody();
        Assertions.assertNotNull(body);
        Assertions.assertTrue(body.contains("Ara") || body.contains("John"));
    }

    @And("the response should contain assigned trainers")
    public void theResponseShouldContainAssignedTrainers(DataTable dataTable) {
        String body = getResponseBody();
        Assertions.assertNotNull(body);

        for (String username : normalizeSingleColumnTable(dataTable)) {
            if (!username.isBlank() && !"[empty]".equalsIgnoreCase(username)) {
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
                compact.contains("[]"),
                String.format("Expected empty assigned trainers list but got: %s", compact)
        );
    }

    @Given("trainee trainings exist for trainee {string}")
    public void traineeTrainingsExistForTrainee(String traineeUsername) {
        scenarioContext.setUsername(traineeUsername);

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
                        101L,
                        202L,
                        "Yoga Session",
                        TrainingTypeName.YOGA,
                        LocalDate.of(2025, 3, 20),
                        45,
                        "John",
                        "George"
                ),
                buildTraining(
                        3L,
                        101L,
                        201L,
                        "Old Fitness",
                        TrainingTypeName.FITNESS,
                        LocalDate.of(2025, 2, 10),
                        30,
                        "Ara",
                        "George"
                )
        );

        scenarioContext.setTraineeTrainings(trainings);

        List<Training> dateRangeFiltered = trainings.stream()
                .filter(t -> !t.getTrainingDate().isBefore(LocalDate.of(2025, 3, 1)))
                .filter(t -> !t.getTrainingDate().isAfter(LocalDate.of(2025, 3, 31)))
                .toList();

        when(trainingService.findTraineeTrainings(
                ArgumentMatchers.eq(traineeUsername),
                ArgumentMatchers.argThat(filter ->
                        filter != null
                                && filter.fromDate() == null
                                && filter.toDate() == null
                                && filter.trainerName() == null
                                && filter.trainingType() == null
                )
        )).thenReturn(trainings);

        when(trainingService.findTraineeTrainings(
                ArgumentMatchers.eq(traineeUsername),
                ArgumentMatchers.argThat(filter ->
                        filter != null
                                && LocalDate.of(2025, 3, 1).equals(filter.fromDate())
                                && LocalDate.of(2025, 3, 31).equals(filter.toDate())
                                && filter.trainerName() == null
                                && filter.trainingType() == null
                )
        )).thenReturn(dateRangeFiltered);

        when(trainingService.findTraineeTrainings(
                ArgumentMatchers.eq(traineeUsername),
                ArgumentMatchers.argThat(filter ->
                        filter != null
                                && filter.fromDate() == null
                                && filter.toDate() == null
                                && "Ara".equals(filter.trainerName())
                                && filter.trainingType() == null
                )
        )).thenReturn(
                trainings.stream()
                        .filter(t -> t.getTrainerName() != null && t.getTrainerName().contains("Ara"))
                        .toList()
        );

        when(trainingService.findTraineeTrainings(
                ArgumentMatchers.eq(traineeUsername),
                ArgumentMatchers.argThat(filter ->
                        filter != null
                                && filter.fromDate() == null
                                && filter.toDate() == null
                                && filter.trainerName() == null
                                && TrainingTypeName.FITNESS.equals(filter.trainingType())
                )
        )).thenReturn(
                trainings.stream()
                        .filter(t -> TrainingTypeName.FITNESS.equals(t.getTrainingType()))
                        .toList()
        );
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
            Assertions.assertTrue(body.contains("Morning Fitness"));
            Assertions.assertTrue(body.contains("Old Fitness"));
            Assertions.assertFalse(body.contains("Yoga Session"));
        }
    }

    private Trainee buildTrainee(
            String username,
            String firstName,
            String lastName,
            boolean active,
            String address,
            LocalDate dateOfBirth
    ) {
        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setActive(active);
        trainee.setAddress(address);
        trainee.setDateOfBirth(dateOfBirth);
        trainee.setPassword("generatedPass123");
        return trainee;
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

    private String extractFirstName(String username) {
        int dot = username.indexOf('.');
        return dot > 0 ? username.substring(0, dot) : username;
    }

    private String extractLastName(String username) {
        int dot = username.indexOf('.');
        return (dot > 0 && dot < username.length() - 1)
                ? username.substring(dot + 1)
                : "User";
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

    private List<String> normalizeSingleColumnTable(DataTable dataTable) {
        List<List<String>> rows = dataTable.cells();
        List<String> result = new ArrayList<>();

        for (List<String> row : rows) {
            if (row.isEmpty()) {
                result.add("");
            } else {
                result.add(row.getFirst() == null ? "" : row.getFirst().trim());
            }
        }

        return result;
    }
}