package com.example.gymyou.util;

import com.example.gymyou.exception.ReadingCSVException;
import com.example.gymyou.facade.GymFacade;
import com.example.gymyou.model.TrainingType;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TrainingTypeRepository;
import com.opencsv.CSVReaderHeaderAware;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.core.env.Environment;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@RequiredArgsConstructor
@Component
public class CsvFacadeSeeder implements BeanPostProcessor {

    private final Environment env;
    private final ResourceLoader resourceLoader;
    private final AtomicBoolean seeded = new AtomicBoolean(false);

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {

        if (bean instanceof TrainingTypeRepository repo) {
            seedTrainingTypes(repo);
            return bean;
        }

        if (bean instanceof GymFacade facade) {
            boolean enabled = env.getProperty("app.seed.csv.enabled", Boolean.class, true);
            if (!enabled) {
                log.info("CSV seeding is disabled (app.seed.csv.enabled=false)");
                return bean;
            }

            if (seeded.get()) return bean;

            synchronized (this) {
                if (seeded.get()) return bean;

                String base = env.getProperty("app.seed.csv.dir", "classpath:/seed/");

                try {
                    seedTrainees(facade, base + "trainees.csv");
                    seedTrainers(facade, base + "trainers.csv");
                    seedTrainings(facade, base + "trainings.csv");
                    log.info("CSV seeding completed");
                } catch (Exception e) {
                    log.error("CSV seeding failed: {}", e.getMessage(), e);
                } finally {
                    seeded.set(true);
                }
            }
            return bean;
        }

        return bean;
    }

    // TRAINING TYPES SEED

    private void seedTrainingTypes(TrainingTypeRepository trainingTypeRepository) {
        long existing = trainingTypeRepository.findAll().size();
        if (existing > 0) {
            log.info("TrainingType storage already has {} item(s) — skip", existing);
            return;
        }
        for (TrainingTypeName trainingType : TrainingTypeName.values()) {
            TrainingType trainingTypeToAdd = new TrainingType();
            trainingTypeToAdd.setTrainingTypeName(trainingType);
            trainingTypeRepository.save(trainingTypeToAdd);
        }
        log.info("Seeded {} training type(s) into trainingTypeStorage", trainingTypeRepository.findAll().size());
    }


    // CSV SEEDERS

    private void seedTrainees(GymFacade facade, String location) {
        List<Map<String, String>> rows = readCsv(location);
        if (rows.isEmpty()) {
            log.info("No trainees to seed ({} not found or empty)", location);
            return;
        }

        int numberOfTrainees = 0;
        for (Map<String, String> row : rows) {
            try {
                String firstName = required(row, "firstName");
                String lastName = required(row, "lastName");
                String address = required(row, "address");
                LocalDate dateOfBirth = LocalDate.parse(required(row, "dateOfBirth"));
                facade.createTrainee(firstName, lastName, dateOfBirth, address);
                numberOfTrainees++;
            } catch (Exception e) {
                log.error("Failed to create trainee from row {}: {}", row, e.getMessage(), e);
            }
        }
        log.info("Seeded {} trainee(s) from {}", numberOfTrainees, location);
    }

    private void seedTrainers(GymFacade facade, String location) {
        List<Map<String, String>> rows = readCsv(location);
        if (rows.isEmpty()) {
            log.info("No trainers to seed ({} not found or empty)", location);
            return;
        }

        int numberOfTrainers = 0;
        for (Map<String, String> row : rows) {
            try {
                String firstName = required(row, "firstName");
                String lastName = required(row, "lastName");
                String specializationRaw = required(row, "specialization").trim().toUpperCase(Locale.ROOT);
                TrainingTypeName specialization = TrainingTypeName.valueOf(specializationRaw);
                facade.createTrainer(firstName, lastName, specialization);
                numberOfTrainers++;
            } catch (Exception e) {
                log.error("Failed to create trainer from row {}: {}", row, e.getMessage(), e);
            }
        }
        log.info("Seeded {} trainer(s) from {}", numberOfTrainers, location);
    }

    private void seedTrainings(GymFacade facade, String location) {
        List<Map<String, String>> rows = readCsv(location);
        if (rows.isEmpty()) {
            log.info("No trainings to seed ({} not found or empty)", location);
            return;
        }

        int numberOfTrainings = 0;
        for (Map<String, String> row : rows) {
            try {
                String traineeUsername = required(row, "traineeUsername");
                String trainerUsername = required(row, "trainerUsername");
                String trainingName = required(row, "trainingName");
                LocalDate trainingDate = LocalDate.parse(required(row, "trainingDate"));
                String typeRaw = required(row, "trainingType").trim().toUpperCase(Locale.ROOT);
                TrainingTypeName trainingType = TrainingTypeName.valueOf(typeRaw);
                Integer duration = Integer.valueOf(required(row, "trainingDurationMinutes"));

                facade.createTraining(
                        traineeUsername,
                        trainerUsername,
                        trainingName,
                        trainingDate,
                        trainingType,
                        duration
                );
                numberOfTrainings++;
            } catch (Exception ex) {
                log.error("Failed to create training from row {}: {}", row, ex.getMessage(), ex);
            }
        }
        log.info("Seeded {} training(s) from {}", numberOfTrainings, location);
    }

    // CSV UTILS

    private List<Map<String, String>> readCsv(String location) {
        try {
            Resource resource = resourceLoader.getResource(location);
            if (!resource.exists()) {
                return List.of();
            }
            List<Map<String, String>> rows = new ArrayList<>();
            try (InputStream inputStream = resource.getInputStream();
                 CSVReaderHeaderAware reader = new CSVReaderHeaderAware(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                Map<String, String> row;
                while ((row = reader.readMap()) != null) {
                    Map<String, String> cleaned = new LinkedHashMap<>();
                    for (Map.Entry<String, String> entry : row.entrySet()) {
                        String key = entry.getKey();
                        String value = entry.getValue();
                        if (key == null) {
                            continue;
                        }
                        if (value != null) value = value.trim();
                        cleaned.put(key.trim(), value);
                    }
                    boolean allBlank = cleaned.values().stream().allMatch(value -> value == null || value.isBlank());
                    if (!allBlank) {
                        rows.add(cleaned);
                    }
                }
            }
            return rows;
        } catch (Exception e) {
            log.error("Error reading CSV {}: {}", location, e.getMessage(), e);
            throw new ReadingCSVException("Error reading CSV " + location + " :" + e.getMessage());
        }
    }

    private String required(Map<String, String> row, String key) {
        String requiredField = row.get(key);
        if (requiredField == null || requiredField.isBlank()) {
            log.error("Missing required column '" + key + "'");
            throw new IllegalArgumentException("Missing required column '" + key + "'");
        }
        return requiredField.trim();
    }
}