package org.example.trainerworkloadservice.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.dto.MonthlyWorkloadReportMessage;
import org.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import org.example.trainerworkloadservice.entity.TrainerEntity;
import org.example.trainerworkloadservice.logging.TransactionContext;
import org.example.trainerworkloadservice.repository.TrainerRepository;
import org.example.trainerworkloadservice.service.WorkloadService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class MonthlyWorkloadReportSender {

    private final TrainerRepository trainerRepository;
    private final MonthlyWorkloadReportPublisher monthlyWorkloadReportPublisher;
    private final WorkloadService workloadService;

    @Scheduled(cron = "0 31 * * * *")
//    @Scheduled(cron = "0 0 2 1 * *")
    public void sendMonthlyReports() {

        log.info("Starting monthly workload report job");

        List<TrainerEntity> trainers = trainerRepository.findAll();

        for (TrainerEntity trainerEntity : trainers) {

            MonthlyWorkloadResponse monthlyWorkloadResponse =
                    workloadService.getTrainerMonthlySummary(trainerEntity.getUsername());
            MonthlyWorkloadReportMessage message =
                    new MonthlyWorkloadReportMessage(
                            UUID.randomUUID().toString(),
                            Instant.now(),
                            TransactionContext.getOrCreateTransactionId(),
                            monthlyWorkloadResponse.getTrainerUsername(),
                            monthlyWorkloadResponse.getTrainerFirstName(),
                            monthlyWorkloadResponse.getTrainerLastName(),
                            monthlyWorkloadResponse.isTrainerStatus(),
                            monthlyWorkloadResponse.getYears()
                    );

            monthlyWorkloadReportPublisher.publish(message);

            log.info("Sent monthly workload report for trainer={}", trainerEntity.getUsername());
        }

        log.info("Finished monthly workload report job");
    }
}
