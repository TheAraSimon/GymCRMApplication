package org.example.trainerworkloadservice.cucumber;

import org.example.trainerworkloadservice.TrainerWorkloadServiceApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import io.cucumber.spring.CucumberContextConfiguration;

@CucumberContextConfiguration
@SpringBootTest(
        classes = TrainerWorkloadServiceApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "server.port=0",
                "eureka.client.enabled=false",
                "spring.cloud.discovery.enabled=false"
        }
)
@ActiveProfiles("test")
@Testcontainers
public class WorkloadCucumberSpringConfiguration {

    static MongoDBContainer mongo =
            new MongoDBContainer("mongo:7.0");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        if (!mongo.isRunning()) {
            mongo.start();
        }

        registry.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
    }
}