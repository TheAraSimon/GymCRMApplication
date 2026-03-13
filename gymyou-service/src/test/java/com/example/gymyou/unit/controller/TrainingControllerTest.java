package com.example.gymyou.unit.controller;

import com.example.gymyou.client.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import com.example.gymyou.controller.TrainingController;
import com.example.gymyou.dto.training.AddTrainingRequest;
import com.example.gymyou.dto.training.TrainingTypeResponse;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.training.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrainingControllerTest {

    @Mock
    private TrainingService trainingService;

    private TrainingController trainingController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        trainingController = new TrainingController(trainingService);
    }

    private AddTrainingRequest addTrainingRequest() {
        AddTrainingRequest addTrainingRequest = new AddTrainingRequest();
        addTrainingRequest.setTraineeUsername("trainee.u");
        addTrainingRequest.setTrainerUsername("trainer.u");
        addTrainingRequest.setTrainingName("Cardio");
        addTrainingRequest.setTrainingDate(LocalDate.of(2025, 1, 1));
        addTrainingRequest.setTrainingType(TrainingTypeName.FITNESS);
        addTrainingRequest.setDurationMinutes(60);
        return addTrainingRequest;
    }

    @Test
    void givenValidRequest_whenAddTraining_thenCallsServiceAndReturnsOk() {
        AddTrainingRequest request = addTrainingRequest();

        ResponseEntity<Void> response = trainingController.addTraining(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());

        verify(trainingService).create(
                "trainee.u",
                "trainer.u",
                "Cardio",
                LocalDate.of(2025, 1, 1),
                TrainingTypeName.FITNESS,
                60
        );
        verifyNoMoreInteractions(trainingService);
    }

    @Test
    void whenDeleteTraining_thenCallsServiceAndReturnsOk() {
        Long id = 10L;

        ResponseEntity<Void> response = trainingController.deleteTraining(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());

        verify(trainingService).delete(10L);
        verifyNoMoreInteractions(trainingService);
    }

    @Test
    void whenGetTrainingTypes_thenCallsServiceAndMapsResponses() {
        TrainingTypeName type1 = TrainingTypeName.values()[0];
        TrainingTypeName type2 = TrainingTypeName.values().length > 1
                ? TrainingTypeName.values()[1]
                : TrainingTypeName.values()[0];

        when(trainingService.getTrainingTypes())
                .thenReturn(List.of(type1, type2));

        List<TrainingTypeResponse> result = trainingController.getTrainingTypes();

        verify(trainingService).getTrainingTypes();
        verifyNoMoreInteractions(trainingService);

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(type1, result.get(0).getName());
        assertEquals(type2, result.get(1).getName());
    }


    @Test
    void givenUsername_whenGetTrainerMonthlySummary_thenReturnsOkWithBody() {
        String username = "trainer.u";

        MonthlyWorkloadResponse responseBody =
                new MonthlyWorkloadResponse(
                        "trainer.u",
                        "trainer",
                        "u",
                        true,
                        List.of()
                );

        when(trainingService.getTrainerMonthlySummary(username))
                .thenReturn(responseBody);

        ResponseEntity<MonthlyWorkloadResponse> response =
                trainingController.getTrainerMonthlySummary(username);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertSame(responseBody, response.getBody());

        verify(trainingService).getTrainerMonthlySummary(username);
        verifyNoMoreInteractions(trainingService);
    }
}
