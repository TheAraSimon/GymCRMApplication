package org.example.trainerworkloadservice.component.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.spring.CucumberContextConfiguration;
import jakarta.validation.Validator;
import org.example.trainerworkloadservice.messaging.WorkloadEventListener;
import org.example.trainerworkloadservice.service.TrainerTrainingSummaryService;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@CucumberContextConfiguration
@ContextConfiguration(classes = WorkloadListenerComponentCucumberConfiguration.TestConfig.class)
@ActiveProfiles("test")
public class WorkloadListenerComponentCucumberConfiguration {

    @TestConfiguration
    static class TestConfig {

        @Bean
        @Primary
        TrainerTrainingSummaryService trainerTrainingSummaryService() {
            return Mockito.mock(TrainerTrainingSummaryService.class);
        }

        @Bean
        Validator validator() {
            return new LocalValidatorFactoryBean();
        }

        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper().findAndRegisterModules();
        }

        @Bean
        WorkloadEventListener workloadEventListener(
                TrainerTrainingSummaryService trainerTrainingSummaryService,
                Validator validator,
                ObjectMapper objectMapper
        ) {
            return new WorkloadEventListener(
                    trainerTrainingSummaryService,
                    validator,
                    objectMapper
            );
        }

        @Bean
        ListenerScenarioContext listenerScenarioContext() {
            return new ListenerScenarioContext();
        }
    }
}