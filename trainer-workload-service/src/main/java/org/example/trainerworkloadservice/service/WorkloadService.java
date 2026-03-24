package org.example.trainerworkloadservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.dto.MonthSummary;
import org.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import org.example.trainerworkloadservice.dto.WorkloadEventMessage;
import org.example.trainerworkloadservice.dto.YearSummary;
import org.example.trainerworkloadservice.entity.TrainerEntity;
import org.example.trainerworkloadservice.entity.TrainerMonthlySummaryEntity;
import org.example.trainerworkloadservice.exception.TrainerNotFoundException;
import org.example.trainerworkloadservice.logging.TransactionContext;
import org.example.trainerworkloadservice.repository.TrainerMonthlySummaryRepository;
import org.example.trainerworkloadservice.repository.TrainerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkloadService {

    private final TrainerRepository trainerRepository;
    private final TrainerMonthlySummaryRepository trainerMonthlySummaryRepository;

    @Transactional
    public void applyEvent(WorkloadEventMessage workloadEventMessage) {
        log.info("txId={} [WorkloadService] Applying {} event for trainer: {}",
                TransactionContext.getTransactionId(), workloadEventMessage.getActionType(),
                workloadEventMessage.getTrainerUsername());

        TrainerEntity trainerEntity = trainerRepository.findById(workloadEventMessage.getTrainerUsername())
                .map(trainer -> {
                    trainer.setFirstName(workloadEventMessage.getTrainerFirstName());
                    trainer.setLastName(workloadEventMessage.getTrainerLastName());
                    trainer.setActive(workloadEventMessage.isActive());
                    return trainer;
                })
                .orElseGet(() -> {
                    TrainerEntity trainer = new TrainerEntity();
                    trainer.setUsername(workloadEventMessage.getTrainerUsername());
                    trainer.setFirstName(workloadEventMessage.getTrainerFirstName());
                    trainer.setLastName(workloadEventMessage.getTrainerLastName());
                    trainer.setActive(workloadEventMessage.isActive());
                    return trainer;
                });

        TrainerEntity finalTrainerEntity = trainerRepository.save(trainerEntity);

        int year = workloadEventMessage.getTrainingDate().getYear();
        int month = workloadEventMessage.getTrainingDate().getMonthValue();

        TrainerMonthlySummaryEntity trainerMonthlySummaryEntity = trainerMonthlySummaryRepository
                .findByTrainer_UsernameAndYearAndMonth(trainerEntity.getUsername(), year, month)
                .orElseGet(() -> {
                    TrainerMonthlySummaryEntity summaryEntity = new TrainerMonthlySummaryEntity();
                    summaryEntity.setTrainer(finalTrainerEntity);
                    summaryEntity.setYear(year);
                    summaryEntity.setMonth(month);
                    summaryEntity.setTotalMinutes(0);
                    return summaryEntity;
                });

        int delta = workloadEventMessage.getTrainingDurationMinutes();
        if (delta < 0) {
            log.warn("txId={} [WorkloadService] Training Duration Minutes must be >= 0",
                    TransactionContext.getTransactionId());
            throw new IllegalArgumentException("trainingDurationMinutes must be >= 0");
        }

        int newTotal = switch (workloadEventMessage.getActionType()) {
            case ADD -> (trainerMonthlySummaryEntity.getTotalMinutes() + delta);
            case DELETE -> (Math.max(0, trainerMonthlySummaryEntity.getTotalMinutes() - delta));
        };

        trainerMonthlySummaryEntity.setTotalMinutes(newTotal);
        trainerMonthlySummaryRepository.save(trainerMonthlySummaryEntity);
    }

    @Transactional(readOnly = true)
    public MonthlyWorkloadResponse getTrainerMonthlySummary(String username) {
        log.info("txId={} [TrainingService] Getting monthly summary for trainer: {}",
                TransactionContext.getOrCreateTransactionId(), username);

        TrainerEntity trainerEntity = trainerRepository.findById(username)
                .orElseThrow(() -> {
                    log.warn("txId={} [WorkloadService] rainer not found: {}",
                            TransactionContext.getTransactionId(), username);
                    return new TrainerNotFoundException(String.format("Trainer not found: %s", username));
                });

        List<Object[]> rows = trainerMonthlySummaryRepository.findYearMonthTotals(username);

        Map<Integer, List<MonthSummary>> byYear = new LinkedHashMap<>();

        for (Object[] row : rows) {
            Integer year = (Integer) row[0];
            Integer month = (Integer) row[1];
            Integer totalMinutes = (Integer) row[2];

            byYear.computeIfAbsent(year, y -> new ArrayList<>())
                    .add(new MonthSummary(month, totalMinutes));
        }

        List<YearSummary> years = byYear.entrySet().stream()
                .map(year -> new YearSummary(year.getKey(), year.getValue()))
                .toList();

        return new MonthlyWorkloadResponse(
                trainerEntity.getUsername(),
                trainerEntity.getFirstName(),
                trainerEntity.getLastName(),
                trainerEntity.isActive(),
                years
        );
    }
}
