package org.example.trainerworkloadservice.component.listener;

import io.cucumber.java.Before;
import lombok.RequiredArgsConstructor;
import org.example.trainerworkloadservice.service.TrainerTrainingSummaryService;
import org.mockito.Mockito;

@RequiredArgsConstructor
public class ListenerHooks {

    private final TrainerTrainingSummaryService trainerTrainingSummaryService;

    @Before
    public void resetMocks() {
        Mockito.reset(trainerTrainingSummaryService);
    }
}