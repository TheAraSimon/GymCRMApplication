package org.example.trainerworkloadservice.component.service;

import io.cucumber.spring.CucumberContextConfiguration;
import org.example.trainerworkloadservice.repository.TrainerTrainingSummaryRepository;
import org.example.trainerworkloadservice.service.TrainerTrainingSummaryService;
import org.mockito.Mockito;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

@CucumberContextConfiguration
@ContextConfiguration(classes = TrainerTrainingSummaryServiceComponentCucumberConfiguration.TestConfig.class)
@ActiveProfiles("test")
public class TrainerTrainingSummaryServiceComponentCucumberConfiguration {

    @TestConfiguration
    static class TestConfig {

        @Bean
        @Primary
        TrainerTrainingSummaryRepository trainerTrainingSummaryRepository() {
            return Mockito.mock(TrainerTrainingSummaryRepository.class);
        }

        @Bean
        TrainerTrainingSummaryService trainerTrainingSummaryService(
                TrainerTrainingSummaryRepository trainerTrainingSummaryRepository
        ) {
            return new TrainerTrainingSummaryService(trainerTrainingSummaryRepository);
        }

        @Bean
        ServiceScenarioContext serviceScenarioContext() {
            return new ServiceScenarioContext();
        }
    }
}