package org.example.trainerworkloadservice.component.service.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import org.example.trainerworkloadservice.document.TrainerTrainingSummaryDocument;
import org.example.trainerworkloadservice.document.TrainingMonthSummary;
import org.example.trainerworkloadservice.document.TrainingYearSummary;
import org.example.trainerworkloadservice.dto.ActionType;
import org.example.trainerworkloadservice.dto.WorkloadEventMessage;
import org.example.trainerworkloadservice.repository.TrainerTrainingSummaryRepository;
import org.example.trainerworkloadservice.service.TrainerTrainingSummaryService;
import org.junit.jupiter.api.Assertions;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class TrainerTrainingSummaryServiceComponentSteps {

    private final TrainerTrainingSummaryService service;
    private final TrainerTrainingSummaryRepository repository;

    @Given("no trainer summary exists for {string}")
    public void noTrainerSummaryExistsFor(String username) {
        Mockito.when(repository.findByTrainerUsername(username))
                .thenReturn(Optional.empty());
    }

    @Given("existing trainer summary for {string} has {int} minutes in year {int} month {int}")
    public void existingTrainerSummaryForHasMinutesInYearMonth(String username, int minutes, int year, int month) {
        TrainerTrainingSummaryDocument document = TrainerTrainingSummaryDocument.builder()
                .trainerUsername(username)
                .trainerFirstName("Ara")
                .trainerLastName("Simon")
                .trainerStatus(true)
                .years(List.of(
                        TrainingYearSummary.builder()
                                .year(year)
                                .months(List.of(
                                        TrainingMonthSummary.builder()
                                                .month(month)
                                                .trainingsSummaryDurationInMinutes(minutes)
                                                .build()
                                ))
                                .build()
                ))
                .build();

        Mockito.when(repository.findByTrainerUsername(username))
                .thenReturn(Optional.of(document));
    }

    @When("service applies ADD event for trainer {string} on {string} with duration {int}")
    public void serviceAppliesAddEventForTrainerOnWithDuration(String username, String date, int duration) {
        applyEvent(username, date, duration, ActionType.ADD);
    }

    @When("service applies DELETE event for trainer {string} on {string} with duration {int}")
    public void serviceAppliesDeleteEventForTrainerOnWithDuration(String username, String date, int duration) {
        applyEvent(username, date, duration, ActionType.DELETE);
    }

    @Then("repository should save summary for {string} with {int} minutes in year {int} month {int}")
    public void repositoryShouldSaveSummaryForWithMinutesInYearMonth(String username, int minutes, int year, int month) {
        ArgumentCaptor<TrainerTrainingSummaryDocument> captor =
                ArgumentCaptor.forClass(TrainerTrainingSummaryDocument.class);

        Mockito.verify(repository).save(captor.capture());

        TrainerTrainingSummaryDocument saved = captor.getValue();
        Assertions.assertEquals(username, saved.getTrainerUsername());

        TrainingYearSummary yearSummary = saved.getYears().stream()
                .filter(y -> y.getYear().equals(year))
                .findFirst()
                .orElseThrow();

        TrainingMonthSummary monthSummary = yearSummary.getMonths().stream()
                .filter(m -> m.getMonth().equals(month))
                .findFirst()
                .orElseThrow();

        Assertions.assertEquals(minutes, monthSummary.getTrainingsSummaryDurationInMinutes());
    }

    private void applyEvent(String username, String date, int duration, ActionType actionType) {
        WorkloadEventMessage event = new WorkloadEventMessage(
                username,
                "Ara",
                "Simon",
                true,
                LocalDate.parse(date),
                duration,
                actionType
        );

        service.applyEvent(event);
    }
}