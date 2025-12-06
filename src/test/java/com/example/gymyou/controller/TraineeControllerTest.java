package com.example.gymyou.controller;

import com.example.gymyou.dto.auth.ChangeActiveStatusRequest;
import com.example.gymyou.dto.auth.TraineeRegistrationRequest;
import com.example.gymyou.dto.auth.UserRegistrationResponse;
import com.example.gymyou.dto.trainee.TraineeProfileResponse;
import com.example.gymyou.dto.trainee.TraineeUpdateRequest;
import com.example.gymyou.dto.trainee.UpdateTraineeTrainersRequest;
import com.example.gymyou.dto.trainee.UpdateTraineeTrainersResponse;
import com.example.gymyou.dto.trainer.TrainerProfileSummaryResponse;
import com.example.gymyou.dto.training.TrainingResponse;
import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.mappers.trainee.TraineeToTraineeProfileResponseMapper;
import com.example.gymyou.service.mappers.trainer.TrainerToTrainerProfileSummaryResponseMapper;
import com.example.gymyou.service.mappers.training.TrainingToTrainingResponseMapper;
import com.example.gymyou.service.users.BasicAuthParser;
import com.example.gymyou.service.users.Credentials;
import com.example.gymyou.service.trainee.TraineeService;
import com.example.gymyou.service.training.TraineeFilter;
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

class TraineeControllerTest {

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainingService trainingService;

    @Mock
    private BasicAuthParser basicAuthParser;

    @Mock
    private TrainerToTrainerProfileSummaryResponseMapper trainerToTrainerProfileSummaryResponseMapper;
    @Mock
    private TraineeToTraineeProfileResponseMapper traineeToTraineeProfileResponseMapper;
    @Mock
    private TrainingToTrainingResponseMapper trainingToTrainingResponseMapper;

    @Captor
    private ArgumentCaptor<TraineeFilter> traineeFilterCaptor;

    private TraineeController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new TraineeController(
                traineeService,
                trainingService,
                basicAuthParser,
                trainerToTrainerProfileSummaryResponseMapper,
                traineeToTraineeProfileResponseMapper,
                trainingToTrainingResponseMapper
        );
    }

    private Credentials credentials() {
        return new Credentials("trainee.u", "pwd");
    }

    private Trainee trainee(String username) {
        Trainee trainee = new Trainee();
        trainee.setUsername(username);
        trainee.setFirstName("Peter");
        trainee.setLastName("Parker");
        trainee.setDateOfBirth(LocalDate.of(2000, 1, 1));
        trainee.setAddress("NYC");
        trainee.setActive(true);
        trainee.setPassword("pwd");
        return trainee;
    }

    private Trainer trainer(String username) {
        Trainer trainer = new Trainer();
        trainer.setUsername(username);
        trainer.setFirstName("Alex");
        trainer.setLastName("Ronaldo");
        trainer.setActive(true);
        return trainer;
    }

    private TrainerProfileSummaryResponse trainerSummary(String username) {
        TrainerProfileSummaryResponse trainerProfileSummaryResponse = new TrainerProfileSummaryResponse();
        trainerProfileSummaryResponse.setUsername(username);
        trainerProfileSummaryResponse.setFirstName("Alex");
        trainerProfileSummaryResponse.setLastName("Ronaldo");
        trainerProfileSummaryResponse.setSpecialization(TrainingTypeName.FITNESS);
        return trainerProfileSummaryResponse;
    }

    private Training training() {
        Training training = new Training();
        training.setTrainingName("Cardio");
        training.setTrainingDate(LocalDate.of(2025, 1, 1));
        training.setTrainingType(TrainingTypeName.FITNESS);
        training.setTrainingDurationMinutes(60);
        training.setTrainerName("Alex.Ronaldo");
        return training;
    }

    @Test
    void givenValidRegistrationRequest_whenRegisterTrainee_thenCallsServiceAndReturnsUserRegistrationResponse() {
        TraineeRegistrationRequest traineeRegistrationRequest = new TraineeRegistrationRequest();
        traineeRegistrationRequest.setFirstName("Peter");
        traineeRegistrationRequest.setLastName("Parker");
        traineeRegistrationRequest.setDateOfBirth(LocalDate.of(2000, 1, 1));
        traineeRegistrationRequest.setAddress("NYC");

        Trainee createdTrainee = trainee("Peter.Parker");
        createdTrainee.setUsername("Peter.Parker");
        createdTrainee.setPassword("generatedPwd");

        when(traineeService.create(
                "Peter",
                "Parker",
                LocalDate.of(2000, 1, 1),
                "NYC"
        )).thenReturn(createdTrainee);

        UserRegistrationResponse userRegistrationResponse = controller.registerTrainee(traineeRegistrationRequest);

        assertEquals("Peter.Parker", userRegistrationResponse.getUsername());
        assertEquals("generatedPwd", userRegistrationResponse.getPassword());
        verify(traineeService).create("Peter", "Parker",
                LocalDate.of(2000, 1, 1), "NYC");
    }

    @Test
    void givenValidAuth_whenGetTraineeProfile_thenReturnsMappedProfile() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        Trainee trainee = trainee("trainee.u");
        when(traineeService.getTraineeByUsername("trainee.u", "pwd"))
                .thenReturn(trainee);

        Trainer trainer1 = trainer("trainer.1");
        Trainer trainer2 = trainer("trainer.2");
        when(traineeService.getTraineesTrainersList("trainee.u", "pwd"))
                .thenReturn(Set.of(trainer1, trainer2));

        TrainerProfileSummaryResponse trainerProfileSummaryResponse1 = trainerSummary("trainer.1");
        TrainerProfileSummaryResponse trainerProfileSummaryResponse2 = trainerSummary("trainer.2");
        when(trainerToTrainerProfileSummaryResponseMapper.mapTrainerToTrainerProfileSummaryResponse(trainer1))
                .thenReturn(trainerProfileSummaryResponse1);
        when(trainerToTrainerProfileSummaryResponseMapper.mapTrainerToTrainerProfileSummaryResponse(trainer2))
                .thenReturn(trainerProfileSummaryResponse2);

        TraineeProfileResponse mappedResponse = new TraineeProfileResponse();
        mappedResponse.setUsername("trainee.u");
        mappedResponse.setFirstName("Peter");
        mappedResponse.setLastName("Parker");
        mappedResponse.setDateOfBirth(LocalDate.of(2000, 1, 1));
        mappedResponse.setAddress("NYC");
        mappedResponse.setActive(true);
        mappedResponse.setTrainers(Set.of(trainerProfileSummaryResponse1, trainerProfileSummaryResponse2));

        when(traineeToTraineeProfileResponseMapper
                .mapTraineeToTraineeProfileResponseMapperWithoutUsername(eq(trainee), any()))
                .thenReturn(mappedResponse);

        TraineeProfileResponse traineeProfileResponse =
                controller.getTraineeProfile("trainee.u", authHeader);

        verify(basicAuthParser).parse(authHeader);
        verify(traineeService).getTraineeByUsername("trainee.u", "pwd");
        verify(traineeService).getTraineesTrainersList("trainee.u", "pwd");

        assertEquals("Peter", traineeProfileResponse.getFirstName());
        assertEquals("Parker", traineeProfileResponse.getLastName());
        assertEquals(LocalDate.of(2000, 1, 1), traineeProfileResponse.getDateOfBirth());
        assertEquals("NYC", traineeProfileResponse.getAddress());
        assertTrue(traineeProfileResponse.isActive());
        assertEquals(2, traineeProfileResponse.getTrainers().size());
        assertTrue(traineeProfileResponse.getTrainers().contains(trainerProfileSummaryResponse1));
        assertTrue(traineeProfileResponse.getTrainers().contains(trainerProfileSummaryResponse2));
    }

    @Test
    void givenValidAuthAndUpdateRequest_whenUpdateTraineeProfile_thenUpdatesAndReturnsProfile() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        TraineeUpdateRequest traineeUpdateRequest = new TraineeUpdateRequest();
        traineeUpdateRequest.setDateOfBirth(LocalDate.of(1999, 5, 10));
        traineeUpdateRequest.setAddress("New Address");
        traineeUpdateRequest.setActive(false);

        Trainee updatedTrainee = trainee("trainee.u");
        updatedTrainee.setDateOfBirth(LocalDate.of(1999, 5, 10));
        updatedTrainee.setAddress("New Address");
        updatedTrainee.setActive(false);

        when(traineeService.update(
                "trainee.u",
                "pwd",
                LocalDate.of(1999, 5, 10),
                "New Address",
                false
        )).thenReturn(updatedTrainee);

        Trainer trainer1 = trainer("trainer.1");
        when(traineeService.getTraineesTrainersList("trainee.u", "pwd"))
                .thenReturn(Set.of(trainer1));

        TrainerProfileSummaryResponse trainerProfileSummaryResponse1 = trainerSummary("trainer.1");
        when(trainerToTrainerProfileSummaryResponseMapper.mapTrainerToTrainerProfileSummaryResponse(trainer1))
                .thenReturn(trainerProfileSummaryResponse1);

        TraineeProfileResponse mappedResponse = new TraineeProfileResponse();
        mappedResponse.setUsername("trainee.u");
        mappedResponse.setFirstName("Peter");
        mappedResponse.setLastName("Parker");
        mappedResponse.setDateOfBirth(LocalDate.of(2000, 1, 1));
        mappedResponse.setAddress("New Address");
        mappedResponse.setActive(true);
        mappedResponse.setTrainers(Set.of(trainerProfileSummaryResponse1));

        when(traineeToTraineeProfileResponseMapper
                .mapTraineeToTraineeProfileResponseMapperWithUsername(eq(updatedTrainee), any()))
                .thenReturn(mappedResponse);

        TraineeProfileResponse traineeProfileResponse =
                controller.updateTraineeProfile("trainee.u", authHeader, traineeUpdateRequest);

        verify(basicAuthParser).ensureSameUser("trainee.u", credentials);
        verify(traineeService).update(
                "trainee.u", "pwd",
                LocalDate.of(1999, 5, 10),
                "New Address",
                false
        );
        verify(traineeService).getTraineesTrainersList("trainee.u", "pwd");

        assertEquals("trainee.u", traineeProfileResponse.getUsername());
        assertEquals("New Address", traineeProfileResponse.getAddress());
        assertEquals(LocalDate.of(2000, 1, 1), traineeProfileResponse.getDateOfBirth());
        assertTrue(traineeProfileResponse.isActive());
        assertEquals(1, traineeProfileResponse.getTrainers().size());
        assertTrue(traineeProfileResponse.getTrainers().contains(trainerProfileSummaryResponse1));
    }

    @Test
    void givenValidAuth_whenDeleteTrainee_thenCallsServiceAndReturnsOk() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        ResponseEntity<Void> response =
                controller.deleteTrainee("trainee.u", authHeader);

        assertEquals(200, response.getStatusCode().value());
        verify(basicAuthParser).ensureSameUser("trainee.u", credentials);
        verify(traineeService).deleteByUsername("trainee.u", "pwd");
    }

    @Test
    void givenValidAuth_whenGetNotAssignedTrainers_thenReturnsMappedList() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        Trainer trainer1 = trainer("trainer.1");
        Trainer trainer2 = trainer("trainer.2");
        when(traineeService.findNotAssignedTrainersToTrainee("trainee.u", "pwd"))
                .thenReturn(List.of(trainer1, trainer2));

        TrainerProfileSummaryResponse trainerProfileSummaryResponse1 = trainerSummary("trainer.1");
        TrainerProfileSummaryResponse trainerProfileSummaryResponse2 = trainerSummary("trainer.2");
        when(trainerToTrainerProfileSummaryResponseMapper.mapTrainerToTrainerProfileSummaryResponse(trainer1)).thenReturn(trainerProfileSummaryResponse1);
        when(trainerToTrainerProfileSummaryResponseMapper.mapTrainerToTrainerProfileSummaryResponse(trainer2)).thenReturn(trainerProfileSummaryResponse2);

        List<TrainerProfileSummaryResponse> result =
                controller.getNotAssignedTrainers("trainee.u", authHeader);

        verify(basicAuthParser).ensureSameUser("trainee.u", credentials);
        verify(traineeService).findNotAssignedTrainersToTrainee("trainee.u", "pwd");
        assertEquals(2, result.size());
        assertTrue(result.contains(trainerProfileSummaryResponse1));
        assertTrue(result.contains(trainerProfileSummaryResponse2));
    }

    @Test
    void givenValidAuthAndUpdateTrainersRequest_whenUpdateTraineeTrainers_thenCallsServiceAndReturnsUpdatedSet() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        UpdateTraineeTrainersRequest updateTraineeTrainersRequest = new UpdateTraineeTrainersRequest();
        updateTraineeTrainersRequest.setTrainerUsernames(List.of("trainer.1", "trainer.2"));

        Trainer trainer1 = trainer("trainer.1");
        Trainer trainer2 = trainer("trainer.2");

        when(traineeService.getTraineesTrainersList("trainee.u", "pwd"))
                .thenReturn(Set.of(trainer1, trainer2));

        TrainerProfileSummaryResponse trainerProfileSummaryResponse1 = trainerSummary("trainer.1");
        TrainerProfileSummaryResponse trainerProfileSummaryResponse2 = trainerSummary("trainer.2");
        when(trainerToTrainerProfileSummaryResponseMapper.mapTrainerToTrainerProfileSummaryResponse(trainer1)).thenReturn(trainerProfileSummaryResponse1);
        when(trainerToTrainerProfileSummaryResponseMapper.mapTrainerToTrainerProfileSummaryResponse(trainer2)).thenReturn(trainerProfileSummaryResponse2);

        UpdateTraineeTrainersResponse updateTraineeTrainersResponse =
                controller.updateTraineeTrainers("trainee.u", authHeader, updateTraineeTrainersRequest);

        verify(basicAuthParser).ensureSameUser("trainee.u", credentials);
        verify(traineeService).updateTrainersOfTrainee("trainee.u", "pwd",
                List.of("trainer.1", "trainer.2"));
        verify(traineeService).getTraineesTrainersList("trainee.u", "pwd");

        assertEquals(2, updateTraineeTrainersResponse.getTrainers().size());
        assertTrue(updateTraineeTrainersResponse.getTrainers().contains(trainerProfileSummaryResponse1));
        assertTrue(updateTraineeTrainersResponse.getTrainers().contains(trainerProfileSummaryResponse2));
    }

    @Test
    void givenValidAuthAndFilters_whenGetTraineeTrainings_thenPassesFilterAndMapsTrainings() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 12, 31);
        String trainerName = "Alex";
        TrainingTypeName type = TrainingTypeName.FITNESS;

        Training training = training();

        TrainingResponse mappedTrainingResponse = new TrainingResponse();
        mappedTrainingResponse.setTrainingName(training.getTrainingName());
        mappedTrainingResponse.setTrainingDate(training.getTrainingDate());
        mappedTrainingResponse.setTrainingType(training.getTrainingType());
        mappedTrainingResponse.setTrainingDurationMinutes(training.getTrainingDurationMinutes());
        mappedTrainingResponse.setCounterpartyName(training.getTrainerName());

        when(trainingService.findTraineeTrainings(eq("trainee.u"), eq("pwd"), any(TraineeFilter.class)))
                .thenReturn(List.of(training));

        when(trainingToTrainingResponseMapper.mapTrainingToTrainingResponse(training, training.getTrainerName()))
                .thenReturn(mappedTrainingResponse);

        List<TrainingResponse> result = controller.getTraineeTrainings(
                "trainee.u",
                authHeader,
                from,
                to,
                trainerName,
                type
        );

        verify(basicAuthParser).ensureSameUser("trainee.u", credentials);

        verify(trainingService).findTraineeTrainings(eq("trainee.u"), eq("pwd"), traineeFilterCaptor.capture());
        TraineeFilter traineeFilter = traineeFilterCaptor.getValue();

        assertEquals(from, traineeFilter.fromDate());
        assertEquals(to, traineeFilter.toDate());
        assertEquals(trainerName, traineeFilter.trainerName());
        assertEquals(type, traineeFilter.trainingType());

        assertEquals(1, result.size());
        TrainingResponse trainingResponse = result.getFirst();
        assertEquals(training.getTrainingName(), trainingResponse.getTrainingName());
        assertEquals(training.getTrainingDate(), trainingResponse.getTrainingDate());
        assertEquals(training.getTrainingType(), trainingResponse.getTrainingType());
        assertEquals(training.getTrainingDurationMinutes(), trainingResponse.getTrainingDurationMinutes());
        assertEquals(training.getTrainerName(), trainingResponse.getCounterpartyName());
    }

    @Test
    void givenActiveTrue_whenChangeActivation_thenCallsActivateAndReturnsOk() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        ChangeActiveStatusRequest changeActiveStatusRequest = new ChangeActiveStatusRequest();
        changeActiveStatusRequest.setActive(true);

        ResponseEntity<Void> response =
                controller.changeActivation("trainee.u", authHeader, changeActiveStatusRequest);

        assertEquals(200, response.getStatusCode().value());
        verify(basicAuthParser).ensureSameUser("trainee.u", credentials);
        verify(traineeService).activate("trainee.u", "pwd");
        verify(traineeService, never()).deactivate(anyString(), anyString());
    }

    @Test
    void givenActiveFalse_whenChangeActivation_thenCallsDeactivateAndReturnsOk() {
        String authHeader = "Basic ...";
        Credentials credentials = credentials();
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        ChangeActiveStatusRequest changeActiveStatusRequest = new ChangeActiveStatusRequest();
        changeActiveStatusRequest.setActive(false);

        ResponseEntity<Void> response =
                controller.changeActivation("trainee.u", authHeader, changeActiveStatusRequest);

        assertEquals(200, response.getStatusCode().value());
        verify(basicAuthParser).ensureSameUser("trainee.u", credentials);
        verify(traineeService).deactivate("trainee.u", "pwd");
        verify(traineeService, never()).activate(anyString(), anyString());
    }
}
