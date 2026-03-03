package org.example.trainerworkloadservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.trainerworkloadservice.dto.MonthlyWorkloadReportMessage;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;

import java.util.Map;

@Configuration
@EnableJms
public class JmsConfig {

    @Bean
    public MessageConverter jacksonJmsMessageConverter(ObjectMapper objectMapper) {
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT);
        converter.setTypeIdPropertyName("_type");
        converter.setObjectMapper(objectMapper);

        converter.setTypeIdMappings(Map.of(
                "WorkloadEventMessage", org.example.trainerworkloadservice.dto.WorkloadEventMessage.class,
                "WorkloadReportMessage", MonthlyWorkloadReportMessage.class
        ));

        return converter;
    }
}
