package org.example.trainerworkloadservice.integration.stepdefs;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import org.awaitility.Awaitility;
import org.example.trainerworkloadservice.document.TrainerTrainingSummaryDocument;
import org.example.trainerworkloadservice.document.TrainingMonthSummary;
import org.example.trainerworkloadservice.document.TrainingYearSummary;
import org.example.trainerworkloadservice.dto.ActionType;
import org.example.trainerworkloadservice.dto.WorkloadEventMessage;
import org.example.trainerworkloadservice.repository.TrainerTrainingSummaryRepository;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;

import java.time.Duration;
import java.time.LocalDate;

@RequiredArgsConstructor
public class WorkloadListenerSteps {

    private final TrainerTrainingSummaryRepository repository;
    private final ObjectMapper objectMapper;
    private final JmsTemplate jmsTemplate;

    @Value("${app.messaging.workload.events-queue}")
    private String queueName;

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

        sendRawEvent(message);
    }

    @Then("trainer summary for {string} should have {int} minutes in year {int} month {int}")
    public void trainerSummaryShouldHaveMinutes(String username, int minutes, int year, int month) {
        Awaitility.await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(200))
                .untilAsserted(() -> {
                    TrainerTrainingSummaryDocument doc = repository.findByTrainerUsername(username)
                            .orElseThrow(() -> new AssertionError(String.format("Trainer summary not found for %s", username)));

                    TrainingYearSummary yearSummary = doc.getYears().stream()
                            .filter(y -> y.getYear().equals(year))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError(String.format("Year %s not found", year)));

                    TrainingMonthSummary monthSummary = yearSummary.getMonths().stream()
                            .filter(m -> m.getMonth().equals(month))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError(String.format("Month %s not found", month)));

                    Assertions.assertEquals(minutes, monthSummary.getTrainingsSummaryDurationInMinutes());
                });
    }

    @Then("no trainer summaries should exist")
    public void noTrainerSummariesShouldExist() {
        Awaitility.await()
                .during(Duration.ofSeconds(2))
                .atMost(Duration.ofSeconds(3))
                .untilAsserted(() ->
                        Assertions.assertEquals(0, repository.count())
                );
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

        sendRawEvent(message);
    }

    private void sendRawEvent(WorkloadEventMessage message) throws Exception {
        String payload = objectMapper.writeValueAsString(message);

        jmsTemplate.send(queueName, session -> {
            TextMessage textMessage = session.createTextMessage(payload);
            textMessage.setStringProperty("eventId", "event-1");
            textMessage.setStringProperty("txId", "tx-1");
            return textMessage;
        });
    }
}