package com.example.gymyou.client.messaging;

import com.example.gymyou.client.messaging.dto.WorkloadEventMessage;
import com.example.gymyou.client.messaging.dto.WorkloadEventPayload;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkloadEventPublisher {

    private final JmsTemplate jmsTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.messaging.workload.events-queue}")
    private String queueName;

    public void publish(WorkloadEventMessage workloadEventMessage) {
        jmsTemplate.send(queueName, session -> {
            WorkloadEventPayload workloadEventPayload = new WorkloadEventPayload(
                    workloadEventMessage.getTrainerUsername(),
                    workloadEventMessage.getTrainerFirstName(),
                    workloadEventMessage.getTrainerLastName(),
                    workloadEventMessage.isActive(),
                    workloadEventMessage.getTrainingDate(),
                    workloadEventMessage.getTrainingDurationMinutes(),
                    workloadEventMessage.getActionType()
            );

            String json = toJson(workloadEventPayload);

            TextMessage message = session.createTextMessage(json);

            message.setJMSCorrelationID(workloadEventMessage.getEventId());

            message.setStringProperty("eventId", workloadEventMessage.getEventId());
            message.setStringProperty("occurredAt", workloadEventMessage.getOccurredAt().toString());
            message.setStringProperty("txId", workloadEventMessage.getTxId());

            return message;
        });
    }

    private String toJson(WorkloadEventPayload workloadEventPayload) {
        try {
            return objectMapper.writeValueAsString(workloadEventPayload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(String.format("Failed to serialize workload event payload: %s", e));
        }
    }
}
