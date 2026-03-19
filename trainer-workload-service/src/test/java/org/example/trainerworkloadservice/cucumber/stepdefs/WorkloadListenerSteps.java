package org.example.trainerworkloadservice.cucumber.stepdefs;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import org.example.trainerworkloadservice.cucumber.ScenarioContext;
import org.example.trainerworkloadservice.document.TrainerTrainingSummaryDocument;
import org.example.trainerworkloadservice.document.TrainingMonthSummary;
import org.example.trainerworkloadservice.document.TrainingYearSummary;
import org.example.trainerworkloadservice.dto.WorkloadEventMessage;
import org.example.trainerworkloadservice.messaging.WorkloadEventListener;
import org.example.trainerworkloadservice.dto.ActionType;
import org.example.trainerworkloadservice.repository.TrainerTrainingSummaryRepository;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDate;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RequiredArgsConstructor
public class WorkloadListenerSteps {

    private final WorkloadEventListener listener;
    private final TrainerTrainingSummaryRepository repository;
    private final ObjectMapper objectMapper;
    private final ScenarioContext scenarioContext;

    @When("workload listener receives ADD event for trainer {string} on {string} with duration {int}")
    public void workloadListenerReceivesAddEvent(String username, String date, int duration) throws Exception {
        sendEvent(username, date, duration, ActionType.ADD);
    }

    @When("workload listener receives DELETE event for trainer {string} on {string} with duration {int}")
    public void workloadListenerReceivesDeleteEvent(String username, String date, int duration) throws Exception {
        sendEvent(username, date, duration, ActionType.DELETE);
    }

    @When("workload listener receives invalid event without trainer username")
    public void workloadListenerReceivesInvalidEventWithoutTrainerUsername() throws Exception {
        WorkloadEventMessage message = new WorkloadEventMessage(
                null,
                "Ara",
                "Simon",
                true,
                LocalDate.of(2025, 3, 5),
                60,
                ActionType.ADD
        );

        TextMessage textMessage = mock(TextMessage.class);
        when(textMessage.getStringProperty("eventId")).thenReturn("event-1");
        when(textMessage.getStringProperty("txId")).thenReturn("tx-1");
        when(textMessage.getText()).thenReturn(objectMapper.writeValueAsString(message));

        try {
            listener.onMessage(textMessage);
        } catch (Exception e) {
            scenarioContext.setException(e);
        }
    }

    @Then("trainer summary for {string} should have {int} minutes in year {int} month {int}")
    public void trainerSummaryShouldHaveMinutes(String username, int minutes, int year, int month) {
        TrainerTrainingSummaryDocument doc = repository.findByTrainerUsername(username)
                .orElseThrow();

        TrainingYearSummary yearSummary = doc.getYears().stream()
                .filter(y -> y.getYear().equals(year))
                .findFirst()
                .orElseThrow();

        TrainingMonthSummary monthSummary = yearSummary.getMonths().stream()
                .filter(m -> m.getMonth().equals(month))
                .findFirst()
                .orElseThrow();

        Assertions.assertEquals(minutes, monthSummary.getTrainingsSummaryDuration());
    }

    @Then("listener processing should fail with IllegalArgumentException")
    public void listenerProcessingShouldFailWithIllegalArgumentException() {
        Assertions.assertNotNull(scenarioContext.getException());
        Assertions.assertInstanceOf(IllegalArgumentException.class, scenarioContext.getException());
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

        TextMessage textMessage = mock(TextMessage.class);
        when(textMessage.getStringProperty("eventId")).thenReturn("event-1");
        when(textMessage.getStringProperty("txId")).thenReturn("tx-1");
        when(textMessage.getText()).thenReturn(objectMapper.writeValueAsString(message));

        listener.onMessage(textMessage);
    }
}