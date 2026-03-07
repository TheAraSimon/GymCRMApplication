package org.example.trainerworkloadservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.document.TrainerTrainingSummaryDocument;
import org.example.trainerworkloadservice.document.TrainingMonthSummary;
import org.example.trainerworkloadservice.document.TrainingYearSummary;
import org.example.trainerworkloadservice.dto.MonthSummary;
import org.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import org.example.trainerworkloadservice.dto.WorkloadEventRequest;
import org.example.trainerworkloadservice.dto.YearSummary;
import org.example.trainerworkloadservice.exception.TrainerNotFoundException;
import org.example.trainerworkloadservice.logging.TransactionContext;
import org.example.trainerworkloadservice.repository.TrainerTrainingSummaryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class TrainerTrainingSummaryService {

    private final TrainerTrainingSummaryRepository trainerTrainingSummaryRepository;

    public void applyEvent(WorkloadEventRequest workloadEventRequest) {
        log.info("txId={} [Trainer Training Summary Service] Applying {} event for trainer: {}",
                TransactionContext.getTransactionId(), workloadEventRequest.getActionType(),
                workloadEventRequest.getTrainerUsername());

        int yearValue = workloadEventRequest.getTrainingDate().getYear();
        int monthValue = workloadEventRequest.getTrainingDate().getMonthValue();

        TrainerTrainingSummaryDocument document = trainerTrainingSummaryRepository
                .findByTrainerUsername(workloadEventRequest.getTrainerUsername())
                .orElseGet(() -> createNewDocument(workloadEventRequest));

        document.setTrainerFirstName(workloadEventRequest.getTrainerFirstName());
        document.setTrainerLastName(workloadEventRequest.getTrainerLastName());
        document.setTrainerStatus(workloadEventRequest.isActive());

        TrainingYearSummary yearSummary = document.getYears().stream()
                .filter(year -> year.getYear().equals(yearValue))
                .findFirst()
                .orElseGet(() -> {
                    TrainingYearSummary newYear = TrainingYearSummary.builder()
                            .year(yearValue)
                            .months(new ArrayList<>())
                            .build();
                    document.getYears().add(newYear);
                    return newYear;
                });

        TrainingMonthSummary monthSummary = yearSummary.getMonths().stream()
                .filter(month -> month.getMonth().equals(monthValue))
                .findFirst()
                .orElseGet(() -> {
                    TrainingMonthSummary newMonth = TrainingMonthSummary.builder()
                            .month(monthValue)
                            .trainingsSummaryDuration(0)
                            .build();
                    yearSummary.getMonths().add(newMonth);
                    return newMonth;
                });

        int currentDuration = monthSummary.getTrainingsSummaryDuration();
        int eventDuration = workloadEventRequest.getTrainingDurationMinutes();

        if (eventDuration < 0) {
            log.warn("txId={} [Trainer Training Summary Service] Training Duration Minutes must be >= 0",
                    TransactionContext.getTransactionId());
            throw new IllegalArgumentException("trainingDurationMinutes must be >= 0");
        }

        int newTotal = switch (workloadEventRequest.getActionType()) {
            case ADD -> (currentDuration + eventDuration);
            case DELETE -> (Math.max(0, currentDuration - eventDuration));
        };

        monthSummary.setTrainingsSummaryDuration(newTotal);

        trainerTrainingSummaryRepository.save(document);
    }

    public MonthlyWorkloadResponse getTrainerMonthlySummary(String username) {
        log.info("txId={} [Trainer Training Summary Service] Getting monthly summary for trainer: {}",
                TransactionContext.getOrCreateTransactionId(), username);

        TrainerTrainingSummaryDocument document = trainerTrainingSummaryRepository
                .findByTrainerUsername(username)
                .orElseThrow(() -> {
                    log.warn("txId={} [Trainer Training Summary Service] rainer not found: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TrainerNotFoundException(String.format("Trainer not found: %s", username));
                });

        List<YearSummary> years = document.getYears().stream()
                .map(y -> new YearSummary(
                        y.getYear(),
                        y.getMonths().stream()
                                .map(m -> new MonthSummary(
                                        m.getMonth(),
                                        m.getTrainingsSummaryDuration()
                                ))
                                .toList()
                ))
                .toList();

        return new MonthlyWorkloadResponse(
                document.getTrainerUsername(),
                document.getTrainerFirstName(),
                document.getTrainerLastName(),
                document.getTrainerStatus(),
                years
        );
    }

    private TrainerTrainingSummaryDocument createNewDocument(WorkloadEventRequest workloadEventRequest) {
        return TrainerTrainingSummaryDocument.builder()
                .trainerUsername(workloadEventRequest.getTrainerUsername())
                .trainerFirstName(workloadEventRequest.getTrainerFirstName())
                .trainerLastName(workloadEventRequest.getTrainerLastName())
                .trainerStatus(workloadEventRequest.isActive())
                .years(new ArrayList<>())
                .build();
    }
}