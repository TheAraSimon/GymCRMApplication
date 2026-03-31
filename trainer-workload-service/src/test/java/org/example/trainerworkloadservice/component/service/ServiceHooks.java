package org.example.trainerworkloadservice.component.service;

import io.cucumber.java.Before;
import lombok.RequiredArgsConstructor;
import org.example.trainerworkloadservice.repository.TrainerTrainingSummaryRepository;
import org.mockito.Mockito;

@RequiredArgsConstructor
public class ServiceHooks {

    private final TrainerTrainingSummaryRepository trainerTrainingSummaryRepository;

    @Before
    public void resetMocks() {
        Mockito.reset(trainerTrainingSummaryRepository);
    }
}