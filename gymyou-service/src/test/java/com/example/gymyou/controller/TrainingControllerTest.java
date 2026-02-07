package com.example.gymyou.controller;

import com.example.gymyou.dto.training.AddTrainingRequest;
import com.example.gymyou.dto.training.TrainingTypeResponse;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.training.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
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

        assertEquals(200, response.getStatusCode().value());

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
    void givenWhenGetTrainingTypes_thenCallsServiceAndMapsResponses() {
        TrainingTypeName[] allTrainingTypeNames = TrainingTypeName.values();
        TrainingTypeName trainingTypeName1 = allTrainingTypeNames[0];
        TrainingTypeName trainingTypeName2 = allTrainingTypeNames.length > 1 ? allTrainingTypeNames[1] : allTrainingTypeNames[0];

        when(trainingService.getTrainingTypes())
                .thenReturn(List.of(trainingTypeName1, trainingTypeName2));

        List<TrainingTypeResponse> result = trainingController.getTrainingTypes();

        verify(trainingService).getTrainingTypes();
        verifyNoMoreInteractions(trainingService);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertNotNull(result.get(0));
        assertNotNull(result.get(1));

        assertEquals(trainingTypeName1, result.get(0).getName());
        assertEquals(trainingTypeName2, result.get(1).getName());
    }
}
