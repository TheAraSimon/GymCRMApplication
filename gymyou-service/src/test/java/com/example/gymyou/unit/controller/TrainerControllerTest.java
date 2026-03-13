package com.example.gymyou.unit.controller;

import com.example.gymyou.controller.TrainerController;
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
import com.example.gymyou.service.mappers.trainee.TraineeToTraineeProfileSummaryResponseMapper;
import com.example.gymyou.service.mappers.trainer.TrainerToTrainerProfileResponseMapper;
import com.example.gymyou.service.mappers.training.TrainingToTrainingResponseMapper;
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
    private TraineeToTraineeProfileSummaryResponseMapper traineeToTraineeProfileSummaryResponseMapper;
    @Mock
    private TrainerToTrainerProfileResponseMapper trainerToTrainerProfileResponseMapper;
    @Mock
    private TrainingToTrainingResponseMapper trainingToTrainingResponseMapper;

    @Captor
    private ArgumentCaptor<TrainerFilter> trainerFilterCaptor;

    private TrainerController trainerController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        trainerController = new TrainerController(
                trainerService,
                trainingService,
                traineeToTraineeProfileSummaryResponseMapper,
                trainerToTrainerProfileResponseMapper,
                trainingToTrainingResponseMapper
        );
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

        UserRegistrationResponse userRegistrationResponse = trainerController.registerTrainer(trainerRegistrationRequest);

        assertEquals("Alex.Ronaldo", userRegistrationResponse.getUsername());
        assertEquals("generatedPwd", userRegistrationResponse.getPassword());
        verify(trainerService).create("Alex", "Ronaldo", TrainingTypeName.FITNESS);
    }

    @Test
    void givenValidUsername_whenGetTrainerProfile_thenReturnsMappedProfile() {
        Trainer trainer = trainer("trainer.u");
        when(trainerService.getTrainerByUsername("trainer.u"))
                .thenReturn(trainer);

        Trainee trainee1 = trainee("trainee.1");
        Trainee trainee2 = trainee("trainee.2");
        when(trainerService.getTrainersTraineesList("trainer.u"))
                .thenReturn(Set.of(trainee1, trainee2));

        TraineeProfileSummaryResponse summary1 = traineeSummary("trainee.1");
        TraineeProfileSummaryResponse summary2 = traineeSummary("trainee.2");

        when(traineeToTraineeProfileSummaryResponseMapper
                .mapTraineeToTraineeProfileSummaryResponse(trainee1))
                .thenReturn(summary1);
        when(traineeToTraineeProfileSummaryResponseMapper
                .mapTraineeToTraineeProfileSummaryResponse(trainee2))
                .thenReturn(summary2);

        TrainerProfileResponse mapped = new TrainerProfileResponse();
        mapped.setFirstName("Alex");
        mapped.setLastName("Ronaldo");
        mapped.setSpecialization(TrainingTypeName.FITNESS);
        mapped.setActive(true);
        mapped.setTrainees(Set.of(summary1, summary2));

        when(trainerToTrainerProfileResponseMapper
                .mapTrainerToTrainerProfileResponseMapperWithoutUsername(
                        eq(trainer),
                        eq(Set.of(summary1, summary2))
                )).thenReturn(mapped);

        TrainerProfileResponse response =
                trainerController.getTrainerProfile("trainer.u");

        verify(trainerService).getTrainerByUsername("trainer.u");
        verify(trainerService).getTrainersTraineesList("trainer.u");
        verify(traineeToTraineeProfileSummaryResponseMapper)
                .mapTraineeToTraineeProfileSummaryResponse(trainee1);
        verify(traineeToTraineeProfileSummaryResponseMapper)
                .mapTraineeToTraineeProfileSummaryResponse(trainee2);
        verify(trainerToTrainerProfileResponseMapper)
                .mapTrainerToTrainerProfileResponseMapperWithoutUsername(eq(trainer), any());

        assertEquals("Alex", response.getFirstName());
        assertEquals("Ronaldo", response.getLastName());
        assertEquals(TrainingTypeName.FITNESS, response.getSpecialization());
        assertTrue(response.isActive());
        assertEquals(2, response.getTrainees().size());
        assertTrue(response.getTrainees().contains(summary1));
        assertTrue(response.getTrainees().contains(summary2));
    }

    @Test
    void givenValidUpdateRequest_whenUpdateTrainerProfile_thenUpdatesAndReturnsProfile() {
        TrainerUpdateRequest updateRequest = new TrainerUpdateRequest();
        updateRequest.setSpecialization(TrainingTypeName.FITNESS);
        updateRequest.setActive(false);

        Trainer updatedTrainer = trainer("trainer.u");
        updatedTrainer.setSpecialization(TrainingTypeName.FITNESS);
        updatedTrainer.setActive(false);

        when(trainerService.update(
                "trainer.u",
                TrainingTypeName.FITNESS,
                false
        )).thenReturn(updatedTrainer);

        Trainee trainee1 = trainee("trainee.1");
        when(trainerService.getTrainersTraineesList("trainer.u"))
                .thenReturn(Set.of(trainee1));

        TraineeProfileSummaryResponse summary1 = traineeSummary("trainee.1");
        when(traineeToTraineeProfileSummaryResponseMapper
                .mapTraineeToTraineeProfileSummaryResponse(trainee1))
                .thenReturn(summary1);

        TrainerProfileResponse mapped = new TrainerProfileResponse();
        mapped.setUsername("trainer.u");
        mapped.setSpecialization(TrainingTypeName.FITNESS);
        mapped.setActive(false);
        mapped.setTrainees(Set.of(summary1));

        when(trainerToTrainerProfileResponseMapper
                .mapTrainerToTrainerProfileResponseMapperWithUsername(
                        eq(updatedTrainer),
                        eq(Set.of(summary1))
                )).thenReturn(mapped);

        TrainerProfileResponse response =
                trainerController.updateTrainerProfile("trainer.u", updateRequest);

        verify(trainerService).update(
                "trainer.u",
                TrainingTypeName.FITNESS,
                false
        );
        verify(trainerService).getTrainersTraineesList("trainer.u");
        verify(trainerToTrainerProfileResponseMapper)
                .mapTrainerToTrainerProfileResponseMapperWithUsername(eq(updatedTrainer), any());

        assertEquals("trainer.u", response.getUsername());
        assertEquals(TrainingTypeName.FITNESS, response.getSpecialization());
        assertFalse(response.isActive());
        assertEquals(1, response.getTrainees().size());
        assertTrue(response.getTrainees().contains(summary1));
    }

    @Test
    void givenFilters_whenGetTrainerTrainings_thenPassesFilterAndMapsTrainings() {
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 12, 31);
        String traineeName = "Peter";

        Training training = training();

        when(trainingService.findTrainerTrainings(eq("trainer.u"), any(TrainerFilter.class)))
                .thenReturn(List.of(training));

        TrainingResponse mapped = new TrainingResponse();
        mapped.setTrainingName(training.getTrainingName());
        mapped.setTrainingDate(training.getTrainingDate());
        mapped.setTrainingType(training.getTrainingType());
        mapped.setTrainingDurationMinutes(training.getTrainingDurationMinutes());
        mapped.setCounterpartyName(training.getTraineeName());

        when(trainingToTrainingResponseMapper
                .mapTrainingToTrainingResponse(eq(training), eq(training.getTraineeName())))
                .thenReturn(mapped);

        List<TrainingResponse> result =
                trainerController.getTrainerTrainings("trainer.u", from, to, traineeName);

        verify(trainingService).findTrainerTrainings(eq("trainer.u"), trainerFilterCaptor.capture());
        TrainerFilter usedFilter = trainerFilterCaptor.getValue();
        assertEquals(from, usedFilter.fromDate());
        assertEquals(to, usedFilter.toDate());
        assertEquals(traineeName, usedFilter.traineeName());

        verify(trainingToTrainingResponseMapper)
                .mapTrainingToTrainingResponse(eq(training), eq(training.getTraineeName()));

        assertEquals(1, result.size());
        TrainingResponse response = result.getFirst();
        assertEquals(training.getTrainingName(), response.getTrainingName());
        assertEquals(training.getTrainingDate(), response.getTrainingDate());
        assertEquals(training.getTrainingType(), response.getTrainingType());
        assertEquals(training.getTrainingDurationMinutes(), response.getTrainingDurationMinutes());
        assertEquals(training.getTraineeName(), response.getCounterpartyName());
    }

    @Test
    void givenActiveTrue_whenChangeActivation_thenCallsActivateAndReturnsOk() {
        ChangeActiveStatusRequest changeActiveStatusRequest = new ChangeActiveStatusRequest();
        changeActiveStatusRequest.setActive(true);

        ResponseEntity<Void> response =
                trainerController.changeActivation("trainer.u", changeActiveStatusRequest);

        assertEquals(200, response.getStatusCode().value());
        verify(trainerService).activate("trainer.u");
        verify(trainerService, never()).deactivate(anyString());
    }

    @Test
    void givenActiveFalse_whenChangeActivation_thenCallsDeactivateAndReturnsOk() {
        ChangeActiveStatusRequest changeActiveStatusRequest = new ChangeActiveStatusRequest();
        changeActiveStatusRequest.setActive(false);

        ResponseEntity<Void> response =
                trainerController.changeActivation("trainer.u", changeActiveStatusRequest);

        assertEquals(200, response.getStatusCode().value());
        verify(trainerService).deactivate("trainer.u");
        verify(trainerService, never()).activate(anyString());
    }
}
