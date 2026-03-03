package org.example.trainerworkloadservice.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.dto.MonthlyWorkloadReportMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MonthlyWorkloadReportPublisher {

    private final JmsTemplate jmsTemplate;

    @Value("${app.messaging.workload.reports-queue}")
    private String queueName;

    public void publish(MonthlyWorkloadReportMessage monthlyWorkloadReportMessage) {
        jmsTemplate.convertAndSend(queueName, monthlyWorkloadReportMessage, message -> {
            message.setJMSCorrelationID(monthlyWorkloadReportMessage.getEventId());
            return message;
        });
    }

}
