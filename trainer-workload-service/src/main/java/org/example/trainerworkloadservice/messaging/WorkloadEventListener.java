package org.example.trainerworkloadservice.messaging;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.dto.WorkloadEventMessage;
import org.example.trainerworkloadservice.dto.WorkloadEventRequest;
import org.example.trainerworkloadservice.logging.TransactionContext;
import org.example.trainerworkloadservice.service.TrainerTrainingSummaryService;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class WorkloadEventListener {

    private final TrainerTrainingSummaryService trainerTrainingSummaryService;
    private final Validator validator;

    @JmsListener(destination = "${app.messaging.workload.events-queue}")
    public void onMessage(WorkloadEventMessage workloadEventMessage) {

        log.info("Received workload event eventId={} txId={}", workloadEventMessage.getEventId(),
                workloadEventMessage.getTxId());

        validateOrThrow(workloadEventMessage);

        TransactionContext.setTransactionId(workloadEventMessage.getTxId());
        trainerTrainingSummaryService.applyEvent(new WorkloadEventRequest(
                workloadEventMessage.getTrainerUsername(),
                workloadEventMessage.getTrainerFirstName(),
                workloadEventMessage.getTrainerFirstName(),
                workloadEventMessage.isActive(),
                workloadEventMessage.getTrainingDate(),
                workloadEventMessage.getTrainingDurationMinutes(),
                workloadEventMessage.getActionType()
        ));
    }

    private void validateOrThrow(WorkloadEventMessage workloadEventMessage) {
        Set<ConstraintViolation<WorkloadEventMessage>> violations =
                validator.validate(workloadEventMessage);
        if (!violations.isEmpty()) {

            String errorMessage = violations.stream()
                    .map(v -> String.format("%s %s", v.getPropertyPath(), v.getMessage()))
                    .collect(Collectors.joining(", "));
            log.warn("Invalid workload message: {}", errorMessage);
            throw new IllegalArgumentException(String.format("Invalid workload message: %s", errorMessage));
        }
    }
}
