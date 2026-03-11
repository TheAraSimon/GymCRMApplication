package org.example.trainerworkloadservice.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.TextMessage;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.dto.WorkloadEventMessage;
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
    private final ObjectMapper objectMapper;

    @JmsListener(destination = "${app.messaging.workload.events-queue}")
    public void onMessage(TextMessage textMessage) throws Exception {

        String eventId = textMessage.getStringProperty("eventId");
        String txId = textMessage.getStringProperty("txId");

        WorkloadEventMessage workloadEventMessage = objectMapper.readValue(textMessage.getText(), WorkloadEventMessage.class);

        log.info("Received workload event eventId={} txId={}", eventId, txId);

        validateOrThrow(workloadEventMessage);

        TransactionContext.setTransactionId(txId);
        try {
            trainerTrainingSummaryService.applyEvent(new WorkloadEventMessage(
                    workloadEventMessage.getTrainerUsername(),
                    workloadEventMessage.getTrainerFirstName(),
                    workloadEventMessage.getTrainerLastName(),
                    workloadEventMessage.isActive(),
                    workloadEventMessage.getTrainingDate(),
                    workloadEventMessage.getTrainingDurationMinutes(),
                    workloadEventMessage.getActionType()
            ));
        } finally {
            TransactionContext.clear();
        }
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
