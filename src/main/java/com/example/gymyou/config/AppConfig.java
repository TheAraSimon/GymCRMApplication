package com.example.gymyou.config;

import com.example.gymyou.model.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class AppConfig {
    @Bean
    public static PropertySourcesPlaceholderConfigurer props() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Bean(name = "userStorage")
    public Map<Long, User> userStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean(name = "traineeStorage")
    public Map<Long, Trainee> traineeStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean(name = "trainerStorage")
    public Map<Long, Trainer> trainerStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean(name = "trainingStorage")
    public Map<Long, Training> trainingStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean(name = "trainingTypeStorage")
    public Map<Long, TrainingType> trainingTypeStorage() {
        return new ConcurrentHashMap<>();
    }

    @Bean(name = "trainee2TrainerStorage")
    public Map<Long, Trainee2Trainer> trainee2TrainerStorage() {
        return new ConcurrentHashMap<>();
    }
}
