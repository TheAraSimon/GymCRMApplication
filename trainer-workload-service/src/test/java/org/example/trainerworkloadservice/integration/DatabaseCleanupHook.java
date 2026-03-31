package org.example.trainerworkloadservice.integration;

import io.cucumber.java.Before;
import lombok.RequiredArgsConstructor;
import org.example.trainerworkloadservice.repository.TrainerTrainingSummaryRepository;

@RequiredArgsConstructor
public class DatabaseCleanupHook {

    private final TrainerTrainingSummaryRepository repository;

    @Before
    public void cleanDatabase() {
        repository.deleteAll();
    }
}