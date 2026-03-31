package org.example.trainerworkloadservice.component.listener.stepdefs;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import org.example.trainerworkloadservice.component.listener.ListenerScenarioContext;
import org.example.trainerworkloadservice.dto.ActionType;
import org.example.trainerworkloadservice.dto.WorkloadEventMessage;
import org.example.trainerworkloadservice.messaging.WorkloadEventListener;
import org.example.trainerworkloadservice.service.TrainerTrainingSummaryService;
import org.junit.jupiter.api.Assertions;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.LocalDate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor
public class WorkloadEventListenerComponentSteps {

    private final WorkloadEventListener workloadEventListener;
    private final TrainerTrainingSummaryService trainerTrainingSummaryService;
    private final ObjectMapper objectMapper;
    private final ListenerScenarioContext listenerScenarioContext;

    @When("workload listener handles ADD event for trainer {string} on {string} with duration {int}")
    public void workloadListenerHandlesAddEvent(String username, String date, int duration) throws Exception {
        sendEvent(username, date, duration, ActionType.ADD);
    }

    @When("workload listener handles DELETE event for trainer {string} on {string} with duration {int}")
    public void workloadListenerHandlesDeleteEvent(String username, String date, int duration) throws Exception {
        sendEvent(username, date, duration, ActionType.DELETE);
    }

    @When("workload listener handles invalid event without trainer username")
    public void workloadListenerHandlesInvalidEventWithoutTrainerUsername() {
        WorkloadEventMessage message = new WorkloadEventMessage(
                null,
                "Ara",
                "Simon",
                true,
                LocalDate.of(2025, 3, 5),
                60,
                ActionType.ADD
        );

        try {
            workloadEventListener.onMessage(toTextMessage(message));
        } catch (Exception e) {
            listenerScenarioContext.setException(e);
        }
    }

    @Then("trainer summary service should receive ADD event for trainer {string} on {string} with duration {int}")
    public void trainerSummaryServiceShouldReceiveAddEvent(String username, String date, int duration) {
        assertCapturedEvent(username, date, duration, ActionType.ADD);
    }

    @Then("trainer summary service should receive DELETE event for trainer {string} on {string} with duration {int}")
    public void trainerSummaryServiceShouldReceiveDeleteEvent(String username, String date, int duration) {
        assertCapturedEvent(username, date, duration, ActionType.DELETE);
    }

    @Then("listener processing should fail with IllegalArgumentException")
    public void listenerProcessingShouldFailWithIllegalArgumentException() {
        Assertions.assertNotNull(listenerScenarioContext.getException());
        Assertions.assertInstanceOf(IllegalArgumentException.class, listenerScenarioContext.getException());
    }

    private void sendEvent(String username, String date, int duration, ActionType actionType) throws Exception {
        WorkloadEventMessage message = new WorkloadEventMessage(
                username,
                "Ara",
                "Simon",
                true,
                LocalDate.parse(date),
                duration,
                actionType
        );

        workloadEventListener.onMessage(toTextMessage(message));
    }

    private TextMessage toTextMessage(WorkloadEventMessage message) throws Exception {
        TextMessage textMessage = mock(TextMessage.class);
        when(textMessage.getStringProperty("eventId")).thenReturn("event-1");
        when(textMessage.getStringProperty("txId")).thenReturn("tx-1");
        when(textMessage.getText()).thenReturn(objectMapper.writeValueAsString(message));
        return textMessage;
    }

    private void assertCapturedEvent(String username, String date, int duration, ActionType actionType) {
        ArgumentCaptor<WorkloadEventMessage> captor = ArgumentCaptor.forClass(WorkloadEventMessage.class);
        Mockito.verify(trainerTrainingSummaryService).applyEvent(captor.capture());

        WorkloadEventMessage captured = captor.getValue();
        Assertions.assertEquals(username, captured.getTrainerUsername());
        Assertions.assertEquals(LocalDate.parse(date), captured.getTrainingDate());
        Assertions.assertEquals(duration, captured.getTrainingDurationMinutes());
        Assertions.assertEquals(actionType, captured.getActionType());
    }
}