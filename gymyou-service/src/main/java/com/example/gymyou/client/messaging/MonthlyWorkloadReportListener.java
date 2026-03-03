package com.example.gymyou.client.messaging;

import com.example.gymyou.client.messaging.dto.MonthlyWorkloadReportMessage;
import com.example.gymyou.logging.TransactionContext;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class MonthlyWorkloadReportListener {

    private final Validator validator;

    @JmsListener(destination = "${app.messaging.workload.reports-queue}")
    public void onMessage(MonthlyWorkloadReportMessage monthlyWorkloadReportMessage) {

        log.info("Received workload event eventId={} txId={} for user={}", monthlyWorkloadReportMessage.getEventId(),
                monthlyWorkloadReportMessage.getTxId(), monthlyWorkloadReportMessage.getTrainerUsername());

        validateOrThrow(monthlyWorkloadReportMessage);

        TransactionContext.setTransactionId(monthlyWorkloadReportMessage.getTxId());

        log.info("Workload event eventId={} txId={} for user={} is correct and ready to be processed", monthlyWorkloadReportMessage.getEventId(),
                monthlyWorkloadReportMessage.getTxId(), monthlyWorkloadReportMessage.getTrainerUsername());
    }

    private void validateOrThrow(MonthlyWorkloadReportMessage monthlyWorkloadReportMessage) {
        Set<ConstraintViolation<MonthlyWorkloadReportMessage>> violations =
                validator.validate(monthlyWorkloadReportMessage);
        if (!violations.isEmpty()) {

            String errorMessage = violations.stream()
                    .map(v -> String.format("%s %s", v.getPropertyPath(), v.getMessage()))
                    .collect(Collectors.joining(", "));
            log.warn("Invalid monthly workload report message: {}", errorMessage);
            throw new IllegalArgumentException(String.format("Invalid workload message: %s", errorMessage));
        }
    }
}
