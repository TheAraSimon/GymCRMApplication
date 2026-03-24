package org.example.trainerworkloadservice.controller;

import org.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import org.example.trainerworkloadservice.dto.WorkloadEventRequest;
import org.example.trainerworkloadservice.service.WorkloadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkloadControllerTest {

    @Mock
    private WorkloadService workloadService;

    private WorkloadController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new WorkloadController(workloadService);
    }

    @Test
    void givenValidRequest_whenAccept_thenCallsServiceAndReturnsOk() {
        WorkloadEventRequest request = mock(WorkloadEventRequest.class);
        when(request.getTrainerUsername()).thenReturn("trainer.u");

        ResponseEntity<Void> response = controller.accept(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());

        verify(workloadService).applyEvent(request);
        verify(request).getTrainerUsername();
        verifyNoMoreInteractions(workloadService);
        verifyNoMoreInteractions(request);
    }

    @Test
    void givenUsername_whenSummary_thenCallsServiceAndReturnsOkWithBody() {
        String username = "trainer.u";

        MonthlyWorkloadResponse expected = mock(MonthlyWorkloadResponse.class);
        when(workloadService.getTrainerMonthlySummary(username)).thenReturn(expected);

        ResponseEntity<MonthlyWorkloadResponse> response = controller.summary(username);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(expected, response.getBody());

        verify(workloadService).getTrainerMonthlySummary(username);
        verifyNoMoreInteractions(workloadService);
    }
}
