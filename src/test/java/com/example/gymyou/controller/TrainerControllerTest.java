package com.example.gymyou.controller;

import com.example.gymyou.dto.auth.ChangeActiveStatusRequest;
import com.example.gymyou.dto.auth.TrainerRegistrationRequest;
import com.example.gymyou.dto.auth.UserRegistrationResponse;
import com.example.gymyou.dto.trainee.TraineeProfileSummaryResponse;
import com.example.gymyou.dto.trainer.TrainerProfileResponse;
import com.example.gymyou.dto.trainer.TrainerUpdateRequest;
import com.example.gymyou.dto.training.TrainingResponse;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.mappers.TraineeToTraineeProfileSummaryResponseMapper;
import com.example.gymyou.service.users.BasicAuthParser;
import com.example.gymyou.service.users.Credentials;
import com.example.gymyou.service.trainer.TrainerService;
import com.example.gymyou.service.training.TrainerFilter;
import com.example.gymyou.service.training.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrainerControllerTest {

    @Mock
    private TrainerService trainerService;

    @Mock
    private TrainingService trainingService;

    @Mock
    private BasicAuthParser basicAuthParser;

    @Mock
    private TraineeToTraineeProfileSummaryResponseMapper traineeToTraineeProfileSummaryResponseMapper;

    @Captor
    private ArgumentCaptor<TrainerFilter> trainerFilterCaptor;

    private TrainerController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new TrainerController(
                trainerService,
                trainingService,
                basicAuthParser,
                traineeToTraineeProfileSummaryResponseMapper
        );
    }

    private Credentials credentials() {
        return new Credentials("trainer.u", "pwd");
    }

    private Trainer trainer(String username) {
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        trainer.setFirstName("Alex");
        trainer.setLastName("Ronaldo");
        trainer.setSpecialization(TrainingTypeName.FITNESS);
        trainer.setActive(true);
        trainer.setPassword("pwd");
        return trainer;
    }

    private Trainee trainee(String username) {
        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        trainee.setFirstName("Peter");
        trainee.setLastName("Parker");
        trainee.setActive(true);
        return trainee;
    }

    private TraineeProfileSummaryResponse traineeSummary(String username) {
        TraineeProfileSummaryResponse traineeProfileSummaryResponse = new TraineeProfileSummaryResponse();
        traineeProfileSummaryResponse.setUsername(username);
        traineeProfileSummaryResponse.setFirstName("Peter");
        traineeProfileSummaryResponse.setLastName("Parker");
        return traineeProfileSummaryResponse;
    }

    private Training training() {
        Training training = new Training();
        training.setTrainingName("Cardio");
        training.setTrainingDate(LocalDate.of(2025, 1, 1));
        training.setTrainingType(TrainingTypeName.FITNESS);
        training.setTrainingDurationMinutes(60);
        training.setTraineeName("Peter.Parker");
        return training;
    }

    @Test
    void givenValidRegistrationRequest_whenRegisterTrainer_thenCallsServiceAndReturnsUserRegistrationResponse() {
        TrainerRegistrationRequest trainerRegistrationRequest = new TrainerRegistrationRequest();
        trainerRegistrationRequest.setFirstName("Alex");
        trainerRegistrationRequest.setLastName("Ronaldo");
        trainerRegistrationRequest.setSpecialization(TrainingTypeName.FITNESS);

        Trainer createdTrainer = trainer("Alex.Ronaldo");
        createdTrainer.setUsername("Alex.Ronaldo");
        createdTrainer.setPassword("generatedPwd");

        when(trainerService.create(
                "Alex",
                "Ronaldo",
                TrainingTypeName.FITNESS
        )).thenReturn(createdTrainer);

        UserRegistrationResponse userRegistrationResponse = controller.registerTrainer(trainerRegistrationRequest);

        assertEquals("Alex.Ronaldo", userRegistrationResponse.getUsername());
        assertEquals("generatedPwd", userRegistrationResponse.getPassword());
        verify(trainerService).create("Alex", "Ronaldo", TrainingTypeName.FITNESS);
    }

    @Test
    void givenValidAuth_whenGetTrainerProfile_thenReturnsMappedProfile() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        Trainer trainer = trainer("trainer.u");
        when(trainerService.getTrainerByUsername("trainer.u", "pwd"))
                .thenReturn(trainer);

        Trainee trainee1 = trainee("trainee.1");
        Trainee trainee2 = trainee("trainee.2");
        when(trainerService.getTrainersTraineesList("trainer.u", "pwd"))
                .thenReturn(Set.of(trainee1, trainee2));

        TraineeProfileSummaryResponse traineeProfileSummaryResponse1 = traineeSummary("trainee.1");
        TraineeProfileSummaryResponse traineeProfileSummaryResponse2 = traineeSummary("trainee.2");
        when(traineeToTraineeProfileSummaryResponseMapper.mapTraineeToTraineeProfileSummaryResponse(trainee1)).thenReturn(traineeProfileSummaryResponse1);
        when(traineeToTraineeProfileSummaryResponseMapper.mapTraineeToTraineeProfileSummaryResponse(trainee2)).thenReturn(traineeProfileSummaryResponse2);

        TrainerProfileResponse trainerProfileResponse =
                controller.getTrainerProfile("trainer.u", authHeader);

        verify(basicAuthParser).parse(authHeader);
        verify(basicAuthParser).ensureSameUser("trainer.u", credentials);
        verify(trainerService).getTrainerByUsername("trainer.u", "pwd");
        verify(trainerService).getTrainersTraineesList("trainer.u", "pwd");

        assertEquals("Alex", trainerProfileResponse.getFirstName());
        assertEquals("Ronaldo", trainerProfileResponse.getLastName());
        assertEquals(TrainingTypeName.FITNESS, trainerProfileResponse.getSpecialization());
        assertTrue(trainerProfileResponse.isActive());
        assertEquals(2, trainerProfileResponse.getTrainees().size());
        assertTrue(trainerProfileResponse.getTrainees().contains(traineeProfileSummaryResponse1));
        assertTrue(trainerProfileResponse.getTrainees().contains(traineeProfileSummaryResponse2));
    }

    @Test
    void givenValidAuthAndUpdateRequest_whenUpdateTrainerProfile_thenUpdatesAndReturnsProfile() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        TrainerUpdateRequest trainerUpdateRequest = new TrainerUpdateRequest();
        trainerUpdateRequest.setSpecialization(TrainingTypeName.FITNESS);
        trainerUpdateRequest.setActive(false);

        Trainer updatedTrainer = trainer("trainer.u");
        updatedTrainer.setSpecialization(TrainingTypeName.FITNESS);
        updatedTrainer.setActive(false);

        when(trainerService.update(
                "trainer.u",
                "pwd",
                TrainingTypeName.FITNESS,
                false
        )).thenReturn(updatedTrainer);

        Trainee trainee1 = trainee("trainee.1");
        when(trainerService.getTrainersTraineesList("trainer.u", "pwd"))
                .thenReturn(Set.of(trainee1));

        TraineeProfileSummaryResponse traineeProfileSummaryResponse1 = traineeSummary("trainee.1");
        when(traineeToTraineeProfileSummaryResponseMapper.mapTraineeToTraineeProfileSummaryResponse(trainee1))
                .thenReturn(traineeProfileSummaryResponse1);

        TrainerProfileResponse trainerProfileResponse =
                controller.updateTrainerProfile("trainer.u", authHeader, trainerUpdateRequest);

        verify(basicAuthParser).ensureSameUser("trainer.u", credentials);
        verify(trainerService).update(
                "trainer.u", "pwd",
                TrainingTypeName.FITNESS,
                false
        );
        verify(trainerService).getTrainersTraineesList("trainer.u", "pwd");

        assertEquals("trainer.u", trainerProfileResponse.getUsername());
        assertEquals(TrainingTypeName.FITNESS, trainerProfileResponse.getSpecialization());
        assertFalse(trainerProfileResponse.isActive());
        assertEquals(1, trainerProfileResponse.getTrainees().size());
        assertTrue(trainerProfileResponse.getTrainees().contains(traineeProfileSummaryResponse1));
    }

    @Test
    void givenValidAuthAndFilters_whenGetTrainerTrainings_thenPassesFilterAndMapsTrainings() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 12, 31);
        String traineeName = "Peter";

        Training training = training();
        when(trainingService.findTrainerTrainings(eq("trainer.u"), eq("pwd"), any(TrainerFilter.class)))
                .thenReturn(List.of(training));

        List<TrainingResponse> result = controller.getTrainerTrainings(
                "trainer.u",
                authHeader,
                from,
                to,
                traineeName
        );

        verify(basicAuthParser).ensureSameUser("trainer.u", credentials);
        verify(trainingService).findTrainerTrainings(eq("trainer.u"), eq("pwd"), trainerFilterCaptor.capture());
        TrainerFilter usedFilter = trainerFilterCaptor.getValue();
        assertEquals(from, usedFilter.fromDate());
        assertEquals(to, usedFilter.toDate());
        assertEquals(traineeName, usedFilter.traineeName());

        assertEquals(1, result.size());
        TrainingResponse trainingResponse = result.getFirst();
        assertEquals(training.getTrainingName(), trainingResponse.getTrainingName());
        assertEquals(training.getTrainingDate(), trainingResponse.getTrainingDate());
        assertEquals(training.getTrainingType(), trainingResponse.getTrainingType());
        assertEquals(training.getTrainingDurationMinutes(), trainingResponse.getTrainingDurationMinutes());
        assertEquals(training.getTraineeName(), trainingResponse.getCounterpartyName());
    }

    @Test
    void givenActiveTrue_whenChangeActivation_thenCallsActivateAndReturnsOk() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        ChangeActiveStatusRequest changeActiveStatusRequest = new ChangeActiveStatusRequest();
        changeActiveStatusRequest.setActive(true);

        ResponseEntity<Void> response =
                controller.changeActivation("trainer.u", authHeader, changeActiveStatusRequest);

        assertEquals(200, response.getStatusCode().value());
        verify(basicAuthParser).ensureSameUser("trainer.u", credentials);
        verify(trainerService).activate("trainer.u", "pwd");
        verify(trainerService, never()).deactivate(anyString(), anyString());
    }

    @Test
    void givenActiveFalse_whenChangeActivation_thenCallsDeactivateAndReturnsOk() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        ChangeActiveStatusRequest changeActiveStatusRequest = new ChangeActiveStatusRequest();
        changeActiveStatusRequest.setActive(false);

        ResponseEntity<Void> response =
                controller.changeActivation("trainer.u", authHeader, changeActiveStatusRequest);

        assertEquals(200, response.getStatusCode().value());
        verify(basicAuthParser).ensureSameUser("trainer.u", credentials);
        verify(trainerService).deactivate("trainer.u", "pwd");
        verify(trainerService, never()).activate(anyString(), anyString());
    }
}
