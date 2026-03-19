package org.example.trainerworkloadservice.component.controller;

import io.cucumber.spring.CucumberContextConfiguration;
import org.example.trainerworkloadservice.config.AppSecurityApiKey;
import org.example.trainerworkloadservice.controller.WorkloadController;
import org.example.trainerworkloadservice.security.ApiKeyAuthenticationFilter;
import org.example.trainerworkloadservice.service.TrainerTrainingSummaryService;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;

@CucumberContextConfiguration
@WebMvcTest(controllers = WorkloadController.class)
@AutoConfigureMockMvc
@Import({
        ApiKeyAuthenticationFilter.class,
        WorkloadControllerComponentCucumberConfiguration.TestConfig.class
})
@ActiveProfiles("test")
public class WorkloadControllerComponentCucumberConfiguration {

    @MockBean
    TrainerTrainingSummaryService trainerTrainingSummaryService;

    @TestConfiguration
    static class TestConfig {

        @Bean
        AppSecurityApiKey appSecurityApiKey() {
            return new AppSecurityApiKey("X-API-KEY", "test-api-key");
        }

        @Bean
        ControllerScenarioContext controllerScenarioContext() {
            return new ControllerScenarioContext();
        }

        @Bean
        SecurityFilterChain securityFilterChain(
                HttpSecurity http,
                ApiKeyAuthenticationFilter apiKeyAuthenticationFilter
        ) throws Exception {
            return http
                    .csrf(AbstractHttpConfigurer::disable)
                    .formLogin(AbstractHttpConfigurer::disable)
                    .httpBasic(AbstractHttpConfigurer::disable)
                    .logout(AbstractHttpConfigurer::disable)
                    .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                    .addFilterBefore(
                            apiKeyAuthenticationFilter,
                            org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class
                    )
                    .build();
        }
    }
}