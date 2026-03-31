package org.example.trainerworkloadservice.integration;

import io.cucumber.spring.CucumberContextConfiguration;
import org.example.trainerworkloadservice.TrainerWorkloadServiceApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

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

    static GenericContainer<?> activeMq =
            new GenericContainer<>("apache/activemq-classic:5.19.2")
                    .withExposedPorts(61616, 8161);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        if (!mongo.isRunning()) {
            mongo.start();
        }

        if (!activeMq.isRunning()) {
            activeMq.start();
        }

        registry.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
        registry.add(
                "spring.activemq.broker-url",
                () -> String.format("tcp://%s:%s", activeMq.getHost(), activeMq.getMappedPort(61616))
        );
    }
}