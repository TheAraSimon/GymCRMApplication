package com.example.gymyou.util;

import com.example.gymyou.exception.ReadingCSVException;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.trainee.TraineeService;
import com.example.gymyou.service.trainer.TrainerService;
import com.example.gymyou.service.training.TrainingServiceWithoutPassword;
import com.opencsv.CSVReaderHeaderAware;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Component
public class CsvSeeder implements BeanPostProcessor {
    private final ResourceLoader resourceLoader;
    private final boolean seedEnabled;
    private final String seedBaseDir;

    public CsvSeeder(
            ResourceLoader resourceLoader,
            @Value("${app.seed.csv.enabled:true}") boolean seedEnabled,
            @Value("${app.seed.csv.dir:classpath:/seed/}") String seedBaseDir
    ) {
        this.resourceLoader = resourceLoader;
        this.seedEnabled = seedEnabled;
        this.seedBaseDir = seedBaseDir;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {

        if (!(bean instanceof TraineeService || bean instanceof TrainerService || bean instanceof TrainingServiceWithoutPassword)) {
            return bean;
        }

        if (!seedEnabled) {
            log.info("txId={} [CsvSeeder] CSV seeding is disabled (app.seed.csv.enabled=false)",
                    TransactionContext.getTransactionId());
            return bean;
        }

        switch (bean) {
            case TraineeService traineeService -> {
                try {
                    seedTrainees(traineeService, seedBaseDir.concat("trainees.csv"));
                } catch (Exception e) {
                    log.error("txId={} [CsvSeeder] CSV seeding failed: {}",
                            TransactionContext.getTransactionId(), e.getMessage());
                    throw new ReadingCSVException(String.format("CSV seeding failed: %s", e.getMessage()));
                }
            }
            case TrainerService trainerService -> {
                try {
                    seedTrainers(trainerService, seedBaseDir.concat("trainers.csv"));
                } catch (Exception e) {
                    log.error("txId={} [CsvSeeder] CSV seeding failed: {}",
                            TransactionContext.getTransactionId(), e.getMessage());
                    throw new ReadingCSVException(String.format("CSV seeding failed: %s", e.getMessage()));
                }
            }
            case TrainingServiceWithoutPassword trainingServiceWithoutPassword -> {
                try {
                    seedTrainings(trainingServiceWithoutPassword, seedBaseDir.concat("trainings.csv"));
                } catch (Exception e) {
                    log.error("txId={} [CsvSeeder] CSV seeding failed: {}",
                            TransactionContext.getTransactionId(), e.getMessage());
                    throw new ReadingCSVException(String.format("CSV seeding failed: %s", e.getMessage()));
                }
            }
            default -> {
            }
        }
        return bean;
    }

    private void seedTrainees(TraineeService traineeService, String location) {
        List<Map<String, String>> rows = readCsv(location);
        if (rows.isEmpty()) {
            log.info("txId={} [CsvSeeder] No trainees to seed ({} not found or empty)",
                    TransactionContext.getTransactionId(), location);
            throw new ReadingCSVException(String.format("No trainees to seed (%s not found or empty)", location));
        }

        int numberOfTrainees = 0;
        for (Map<String, String> row : rows) {
            try {
                String firstName = getRequiredColumnTrimmed(row, "firstName");
                String lastName = getRequiredColumnTrimmed(row, "lastName");
                String address = getRequiredColumnTrimmed(row, "address");
                LocalDate dateOfBirth = LocalDate.parse(getRequiredColumnTrimmed(row, "dateOfBirth"));
                traineeService.create(firstName, lastName, dateOfBirth, address);
                numberOfTrainees++;
            } catch (Exception e) {
                log.error("txId={} [CsvSeeder] Failed to create trainee from row {}: {}",
                        TransactionContext.getTransactionId(), row, e.getMessage());
                throw new ReadingCSVException(String.format("Failed to create trainee from row %s: %s", row, e.getMessage()));
            }
        }
        log.info("txId={} [CsvSeeder] Seeded {} trainee(s) from {}",
                TransactionContext.getTransactionId(), numberOfTrainees, location);
    }

    private void seedTrainers(TrainerService trainerService, String location) {
        List<Map<String, String>> rows = readCsv(location);
        if (rows.isEmpty()) {
            log.info("txId={} [CsvSeeder] No trainers to seed ({} not found or empty)",
                    TransactionContext.getTransactionId(), location);
            throw new ReadingCSVException(String.format("No trainers to seed (%s not found or empty)", location));
        }

        int numberOfTrainers = 0;
        for (Map<String, String> row : rows) {
            try {
                String firstName = getRequiredColumnTrimmed(row, "firstName");
                String lastName = getRequiredColumnTrimmed(row, "lastName");
                String specializationRaw = getRequiredColumnTrimmed(row, "specialization").trim().toUpperCase(Locale.ROOT);
                TrainingTypeName specialization = TrainingTypeName.valueOf(specializationRaw);
                trainerService.create(firstName, lastName, specialization);
                numberOfTrainers++;
            } catch (Exception e) {
                log.error("txId={} [CsvSeeder] Failed to create trainer from row {}: {}",
                        TransactionContext.getTransactionId(), row, e.getMessage());
                throw new ReadingCSVException(String.format("Failed to create trainer from row %s: %s", row, e.getMessage()));
            }
        }
        log.info("txId={} [CsvSeeder] Seeded {} trainer(s) from {}",
                TransactionContext.getTransactionId(), numberOfTrainers, location);
    }

    private void seedTrainings(TrainingServiceWithoutPassword trainingServiceWithoutPassword, String location) {
        List<Map<String, String>> rows = readCsv(location);
        if (rows.isEmpty()) {
            log.info("txId={} [CsvSeeder] No trainings to seed ({} not found or empty)",
                    TransactionContext.getTransactionId(), location);
            throw new ReadingCSVException(String.format("No trainings to seed (%s not found or empty)", location));
        }

        int numberOfTrainings = 0;
        for (Map<String, String> row : rows) {
            try {
                String traineeUsername = getRequiredColumnTrimmed(row, "traineeUsername");
                String trainerUsername = getRequiredColumnTrimmed(row, "trainerUsername");
                String trainingName = getRequiredColumnTrimmed(row, "trainingName");
                LocalDate trainingDate = LocalDate.parse(getRequiredColumnTrimmed(row, "trainingDate"));
                String typeRaw = getRequiredColumnTrimmed(row, "trainingType").trim().toUpperCase(Locale.ROOT);
                TrainingTypeName trainingType = TrainingTypeName.valueOf(typeRaw);
                Integer duration = Integer.valueOf(getRequiredColumnTrimmed(row, "trainingDurationMinutes"));

                trainingServiceWithoutPassword.create(
                        traineeUsername,
                        trainerUsername,
                        trainingName,
                        trainingDate,
                        trainingType,
                        duration
                );
                numberOfTrainings++;
            } catch (Exception e) {
                log.error("txId={} [CsvSeeder] Failed to create training from row {}: {}",
                        TransactionContext.getTransactionId(), row, e.getMessage());
                throw new ReadingCSVException(String.format("Failed to create training from row %s: %s", row, e.getMessage()));
            }
        }
        log.info("txId={} [CsvSeeder] Seeded {} training(s) from {}",
                TransactionContext.getTransactionId(), numberOfTrainings, location);
    }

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
                        if (value != null) {
                            value = value.trim();
                        }
                        cleaned.put(key.trim(), value);
                    }
                    boolean allBlank = cleaned.values().stream()
                            .allMatch(value -> value == null || value.isBlank());
                    if (!allBlank) {
                        rows.add(cleaned);
                    }
                }
            }
            return rows;
        } catch (Exception e) {
            log.error("txId={} [CsvSeeder] Error reading CSV {}: {}",
                    TransactionContext.getTransactionId(), location, e.getMessage(), e);
            throw new ReadingCSVException(String.format("Error reading CSV %s : %s", location, e.getMessage()));
        }
    }

    private String getRequiredColumnTrimmed(Map<String, String> row, String key) {
        String requiredField = row.get(key);
        if (requiredField == null || requiredField.isBlank()) {
            log.error("txId={} [CsvSeeder] Missing required column '{}'",
                    TransactionContext.getTransactionId(), key);
            throw new ReadingCSVException(String.format("Missing required column '%s'", key));
        }
        return requiredField.trim();
    }
}