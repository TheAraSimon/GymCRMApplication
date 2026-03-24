package org.example.trainerworkloadservice.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AppSecurityApiKey.class)
public class PropertiesConfig {
}
