package com.example.gymyou.client.messaging;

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

    public void publish(WorkloadEventMessage workloadEventMessage, String eventId, String occurredAt, String txId) {
        jmsTemplate.send(queueName, session -> {
            String json = toJson(workloadEventMessage);

            TextMessage message = session.createTextMessage(json);

            message.setJMSCorrelationID(eventId);
            message.setStringProperty("eventId", eventId);
            message.setStringProperty("occurredAt", occurredAt);
            message.setStringProperty("txId", txId);

            return message;
        });
    }

    private String toJson(WorkloadEventMessage workloadEventMessage) {
        try {
            return objectMapper.writeValueAsString(workloadEventMessage);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(String.format("Failed to serialize workload event message: %s", e));
        }
    }
}
