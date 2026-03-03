package com.example.gymyou.client.messaging;

import com.example.gymyou.client.messaging.dto.MonthlyWorkloadReportMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;

import java.util.Map;

@Configuration
public class JmsConfig {
    @Bean
    public MessageConverter jacksonJmsMessageConverter(ObjectMapper mapper) {
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");
        converter.setObjectMapper(mapper);

        converter.setTypeIdMappings(Map.of(
                "WorkloadEventMessage", com.example.gymyou.client.messaging.dto.WorkloadEventMessage.class,
                "WorkloadReportMessage", MonthlyWorkloadReportMessage.class
        ));

        return converter;
    }
}
