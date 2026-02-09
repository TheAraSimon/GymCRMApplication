package org.example.trainerhoursservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerhoursservice.dto.MonthSummary;
import org.example.trainerhoursservice.dto.MonthlyWorkloadResponse;
import org.example.trainerhoursservice.dto.WorkloadEventRequest;
import org.example.trainerhoursservice.dto.YearSummary;
import org.example.trainerhoursservice.entity.TrainerEntity;
import org.example.trainerhoursservice.entity.TrainerMonthlySummaryEntity;
import org.example.trainerhoursservice.exception.TrainerNotFoundException;
import org.example.trainerhoursservice.repository.TrainerMonthlySummaryRepository;
import org.example.trainerhoursservice.repository.TrainerRepository;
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
    public void applyEvent(WorkloadEventRequest workloadEventRequest) {

        TrainerEntity trainerEntity = trainerRepository.findById(workloadEventRequest.getTrainerUsername())
                .map(trainer -> {
                    trainer.setFirstName(workloadEventRequest.getTrainerFirstName());
                    trainer.setLastName(workloadEventRequest.getTrainerLastName());
                    trainer.setActive(workloadEventRequest.isActive());
                    return trainer;
                })
                .orElseGet(() -> {
                    TrainerEntity trainer = new TrainerEntity();
                    trainer.setUsername(workloadEventRequest.getTrainerUsername());
                    trainer.setFirstName(workloadEventRequest.getTrainerFirstName());
                    trainer.setLastName(workloadEventRequest.getTrainerLastName());
                    trainer.setActive(workloadEventRequest.isActive());
                    return trainer;
                });

        TrainerEntity finalTrainerEntity = trainerRepository.save(trainerEntity);

        int year = workloadEventRequest.getTrainingDate().getYear();
        int month = workloadEventRequest.getTrainingDate().getMonthValue();

        TrainerMonthlySummaryEntity trainerMonthlySummaryEntity = trainerMonthlySummaryRepository
                .findByTrainerUsernameAndYearAndMonth(trainerEntity.getUsername(), year, month)
                        .orElseGet(() -> {
                            TrainerMonthlySummaryEntity summaryEntity= new TrainerMonthlySummaryEntity();
                            summaryEntity.setTrainer(finalTrainerEntity);
                            summaryEntity.setYear(year);
                            summaryEntity.setMonth(month);
                            summaryEntity.setTotalMinutes(0);
                            return summaryEntity;
                        });

        int delta = workloadEventRequest.getTrainingDurationMinutes();
        if (delta < 0) {
            throw new IllegalArgumentException("trainingDurationMinutes must be >= 0");
        }

        int newTotal = switch (workloadEventRequest.getActionType()) {
            case ADD -> (trainerMonthlySummaryEntity.getTotalMinutes() + delta);
            case DELETE -> (Math.max(0, trainerMonthlySummaryEntity.getTotalMinutes() - delta));
        };

        trainerMonthlySummaryEntity.setTotalMinutes(newTotal);
        trainerMonthlySummaryRepository.save(trainerMonthlySummaryEntity);
    }

    @Transactional(readOnly = true)
    public MonthlyWorkloadResponse getTrainerMonthlySummary(String username) {

        TrainerEntity trainerEntity = trainerRepository.findById(username)
                .orElseThrow(() -> new TrainerNotFoundException("Trainer not found: " + username));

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
