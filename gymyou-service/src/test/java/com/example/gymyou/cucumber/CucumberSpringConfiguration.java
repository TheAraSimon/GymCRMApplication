package com.example.gymyou.cucumber;

import com.example.gymyou.GymyouApplication;
import com.example.gymyou.client.messaging.WorkloadEventPublisher;
import com.example.gymyou.client.trainerworkloadservice.TrainerWorkloadServiceClientAdapter;
import com.example.gymyou.security.BruteForceProtector;
import com.example.gymyou.security.GymyouUserDetailsService;
import com.example.gymyou.security.JwtService;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

@CucumberContextConfiguration
@ActiveProfiles("test")
@SpringBootTest(
        classes = GymyouApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "eureka.client.enabled=false",
                "eureka.client.register-with-eureka=false",
                "eureka.client.fetch-registry=false"
        }
)
public class CucumberSpringConfiguration {

    @MockBean
    private JwtService jwtService;

    @MockBean
    private GymyouUserDetailsService userDetailsService;

    @MockBean
    private WorkloadEventPublisher workloadEventPublisher;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private BruteForceProtector bruteForceProtector;

    @MockBean
    private TrainerWorkloadServiceClientAdapter trainerWorkloadServiceClientAdapter;

    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("gymyou_test")
                    .withUsername("test")
                    .withPassword("test");

    static {
        postgres.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.PostgreSQLDialect");
        registry.add("spring.sql.init.mode", () -> "never");
        registry.add("spring.activemq.listener.auto-startup", () -> "false");
        registry.add("spring.cloud.discovery.enabled", () -> "false");
        registry.add("eureka.client.enabled", () -> "false");
    }
}