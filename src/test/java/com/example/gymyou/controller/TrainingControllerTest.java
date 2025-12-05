package com.example.gymyou.controller;

import com.example.gymyou.dto.training.AddTrainingRequest;
import com.example.gymyou.dto.training.TrainingTypeResponse;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.users.BasicAuthParser;
import com.example.gymyou.service.users.Credentials;
import com.example.gymyou.service.training.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrainingControllerTest {

    @Mock
    private TrainingService trainingService;

    @Mock
    private BasicAuthParser basicAuthParser;

    private TrainingController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new TrainingController(trainingService, basicAuthParser);
    }

    private Credentials credentials(String username) {
        return new Credentials(username, "pwd");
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
    void givenValidAuthAndRequest_whenAddTraining_thenCallsServiceAndReturnsOk() {
        String authHeader = "Basic abc";
        Credentials credentials = credentials("creator.u");
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        AddTrainingRequest addTrainingRequest = addTrainingRequest();

        ResponseEntity<Void> response = controller.addTraining(authHeader, addTrainingRequest);

        assertEquals(200, response.getStatusCode().value());

        verify(basicAuthParser).parse(authHeader);

        verify(trainingService).create(
                "creator.u",
                "pwd",
                "trainee.u",
                "trainer.u",
                "Cardio",
                LocalDate.of(2025, 1, 1),
                TrainingTypeName.FITNESS,
                60
        );
    }

    @Test
    void givenValidAuth_whenGetTrainingTypes_thenCallsServiceAndMapsResponses() {
        String authHeader = "Basic xyz";
        Credentials credentials = credentials("user.u");
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        TrainingTypeName[] allTrainingTypeNames = TrainingTypeName.values();
        TrainingTypeName t1 = allTrainingTypeNames[0];
        TrainingTypeName t2 = allTrainingTypeNames.length > 1 ? allTrainingTypeNames[1] : allTrainingTypeNames[0];

        when(trainingService.getTrainingTypes("user.u", "pwd"))
                .thenReturn(List.of(t1, t2));

        List<TrainingTypeResponse> result = controller.getTrainingTypes(authHeader);

        verify(basicAuthParser).parse(authHeader);
        verify(trainingService).getTrainingTypes("user.u", "pwd");

        assertNotNull(result);
        assertEquals(2, result.size());
        assertNotNull(result.get(0));
        assertNotNull(result.get(1));
    }
}

