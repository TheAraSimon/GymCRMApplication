package com.example.gymyou.client.messaging;

import com.example.gymyou.client.messaging.dto.WorkloadEventMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkloadEventPublisher {

    private final JmsTemplate jmsTemplate;

    @Value("${app.messaging.workload.events-queue}")
    private String queueName;

    public void publish(WorkloadEventMessage workloadEventMessage) {
        jmsTemplate.convertAndSend(queueName, workloadEventMessage, message -> {
            message.setJMSCorrelationID(workloadEventMessage.getEventId());
            return message;
        });
    }

}
