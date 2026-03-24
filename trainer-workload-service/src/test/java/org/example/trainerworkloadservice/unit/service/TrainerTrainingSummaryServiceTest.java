package org.example.trainerworkloadservice.unit.service;

import org.example.trainerworkloadservice.document.TrainerTrainingSummaryDocument;
import org.example.trainerworkloadservice.document.TrainingMonthSummary;
import org.example.trainerworkloadservice.document.TrainingYearSummary;
import org.example.trainerworkloadservice.dto.ActionType;
import org.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import org.example.trainerworkloadservice.dto.WorkloadEventMessage;
import org.example.trainerworkloadservice.dto.YearSummary;
import org.example.trainerworkloadservice.exception.TrainerNotFoundException;
import org.example.trainerworkloadservice.repository.TrainerTrainingSummaryRepository;
import org.example.trainerworkloadservice.service.TrainerTrainingSummaryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TrainerTrainingSummaryServiceTest {

    @Mock
    private TrainerTrainingSummaryRepository trainerTrainingSummaryRepository;

    private TrainerTrainingSummaryService trainerTrainingSummaryService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        trainerTrainingSummaryService = new TrainerTrainingSummaryService(trainerTrainingSummaryRepository);
    }

    private TrainerTrainingSummaryDocument document() {
        return TrainerTrainingSummaryDocument.builder()
                .trainerUsername("trainer.u")
                .trainerFirstName("Old")
                .trainerLastName("Name")
                .trainerStatus(false)
                .years(new ArrayList<>())
                .build();
    }

    private TrainingYearSummary yearSummary(int year, TrainingMonthSummary... months) {
        return TrainingYearSummary.builder()
                .year(year)
                .months(new ArrayList<>(List.of(months)))
                .build();
    }

    private TrainingMonthSummary monthSummary(int month, int duration) {
        return TrainingMonthSummary.builder()
                .month(month)
                .trainingsSummaryDurationInMinutes(duration)
                .build();
    }

    @Test
    void givenExistingTrainerAndNoYearNoMonth_whenApplyAdd_thenCreatesYearMonthAndSaves() {
        WorkloadEventMessage workloadEventMessage = mock(WorkloadEventMessage.class);
        when(workloadEventMessage.getTrainerUsername()).thenReturn("trainer.u");
        when(workloadEventMessage.getTrainerFirstName()).thenReturn("John");
        when(workloadEventMessage.getTrainerLastName()).thenReturn("Doe");
        when(workloadEventMessage.isActive()).thenReturn(true);
        when(workloadEventMessage.getTrainingDate()).thenReturn(LocalDate.of(2024, 3, 10));
        when(workloadEventMessage.getTrainingDurationMinutes()).thenReturn(45);
        when(workloadEventMessage.getActionType()).thenReturn(ActionType.ADD);

        TrainerTrainingSummaryDocument trainerTrainingSummaryDocument = document();

        when(trainerTrainingSummaryRepository.findByTrainerUsername("trainer.u"))
                .thenReturn(Optional.of(trainerTrainingSummaryDocument));
        when(trainerTrainingSummaryRepository.save(any(TrainerTrainingSummaryDocument.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        trainerTrainingSummaryService.applyEvent(workloadEventMessage);

        ArgumentCaptor<TrainerTrainingSummaryDocument> captor =
                ArgumentCaptor.forClass(TrainerTrainingSummaryDocument.class);

        verify(trainerTrainingSummaryRepository).save(captor.capture());

        TrainerTrainingSummaryDocument savedTrainerTrainingSummaryDocument = captor.getValue();
        assertEquals("trainer.u", savedTrainerTrainingSummaryDocument.getTrainerUsername());
        assertEquals("John", savedTrainerTrainingSummaryDocument.getTrainerFirstName());
        assertEquals("Doe", savedTrainerTrainingSummaryDocument.getTrainerLastName());
        assertTrue(savedTrainerTrainingSummaryDocument.getTrainerStatus());

        assertEquals(1, savedTrainerTrainingSummaryDocument.getYears().size());
        TrainingYearSummary year = savedTrainerTrainingSummaryDocument.getYears().getFirst();
        assertEquals(2024, year.getYear());

        assertEquals(1, year.getMonths().size());
        TrainingMonthSummary month = year.getMonths().getFirst();
        assertEquals(3, month.getMonth());
        assertEquals(45, month.getTrainingsSummaryDurationInMinutes());

        verify(trainerTrainingSummaryRepository).findByTrainerUsername("trainer.u");
        verifyNoMoreInteractions(trainerTrainingSummaryRepository);
    }

    @Test
    void givenMissingTrainer_whenApplyAdd_thenCreatesDocumentAndSaves() {
        WorkloadEventMessage workloadEventMessage = mock(WorkloadEventMessage.class);
        when(workloadEventMessage.getTrainerUsername()).thenReturn("new.u");
        when(workloadEventMessage.getTrainerFirstName()).thenReturn("New");
        when(workloadEventMessage.getTrainerLastName()).thenReturn("Trainer");
        when(workloadEventMessage.isActive()).thenReturn(true);
        when(workloadEventMessage.getTrainingDate()).thenReturn(LocalDate.of(2024, 1, 1));
        when(workloadEventMessage.getTrainingDurationMinutes()).thenReturn(30);
        when(workloadEventMessage.getActionType()).thenReturn(ActionType.ADD);

        when(trainerTrainingSummaryRepository.findByTrainerUsername("new.u"))
                .thenReturn(Optional.empty());
        when(trainerTrainingSummaryRepository.save(any(TrainerTrainingSummaryDocument.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        trainerTrainingSummaryService.applyEvent(workloadEventMessage);

        ArgumentCaptor<TrainerTrainingSummaryDocument> captor =
                ArgumentCaptor.forClass(TrainerTrainingSummaryDocument.class);

        verify(trainerTrainingSummaryRepository).save(captor.capture());

        TrainerTrainingSummaryDocument savedTrainerTrainingSummaryDocument = captor.getValue();
        assertEquals("new.u", savedTrainerTrainingSummaryDocument.getTrainerUsername());
        assertEquals("New", savedTrainerTrainingSummaryDocument.getTrainerFirstName());
        assertEquals("Trainer", savedTrainerTrainingSummaryDocument.getTrainerLastName());
        assertTrue(savedTrainerTrainingSummaryDocument.getTrainerStatus());

        assertEquals(1, savedTrainerTrainingSummaryDocument.getYears().size());
        assertEquals(2024, savedTrainerTrainingSummaryDocument.getYears().getFirst().getYear());
        assertEquals(1, savedTrainerTrainingSummaryDocument.getYears().getFirst().getMonths().size());
        assertEquals(30, savedTrainerTrainingSummaryDocument.getYears().getFirst().getMonths().getFirst().getTrainingsSummaryDurationInMinutes());
    }

    @Test
    void givenExistingMonthSummary_whenApplyAdd_thenIncrementsTotal() {
        WorkloadEventMessage workloadEventMessage = mock(WorkloadEventMessage.class);
        when(workloadEventMessage.getTrainerUsername()).thenReturn("trainer.u");
        when(workloadEventMessage.getTrainerFirstName()).thenReturn("John");
        when(workloadEventMessage.getTrainerLastName()).thenReturn("Doe");
        when(workloadEventMessage.isActive()).thenReturn(true);
        when(workloadEventMessage.getTrainingDate()).thenReturn(LocalDate.of(2024, 3, 10));
        when(workloadEventMessage.getTrainingDurationMinutes()).thenReturn(20);
        when(workloadEventMessage.getActionType()).thenReturn(ActionType.ADD);

        TrainerTrainingSummaryDocument trainerTrainingSummaryDocument = document();
        trainerTrainingSummaryDocument.setYears(new ArrayList<>(List.of(
                yearSummary(2024, monthSummary(3, 100))
        )));

        when(trainerTrainingSummaryRepository.findByTrainerUsername("trainer.u"))
                .thenReturn(Optional.of(trainerTrainingSummaryDocument));
        when(trainerTrainingSummaryRepository.save(any(TrainerTrainingSummaryDocument.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        trainerTrainingSummaryService.applyEvent(workloadEventMessage);

        ArgumentCaptor<TrainerTrainingSummaryDocument> captor =
                ArgumentCaptor.forClass(TrainerTrainingSummaryDocument.class);

        verify(trainerTrainingSummaryRepository).save(captor.capture());

        TrainerTrainingSummaryDocument savedTrainerTrainingSummaryDocument = captor.getValue();
        assertEquals(120, savedTrainerTrainingSummaryDocument.getYears().getFirst().getMonths().getFirst().getTrainingsSummaryDurationInMinutes());
    }

    @Test
    void givenExistingMonthSummary_whenApplyDelete_thenDecrementsButNotBelowZero() {
        WorkloadEventMessage workloadEventMessage = mock(WorkloadEventMessage.class);
        when(workloadEventMessage.getTrainerUsername()).thenReturn("trainer.u");
        when(workloadEventMessage.getTrainerFirstName()).thenReturn("John");
        when(workloadEventMessage.getTrainerLastName()).thenReturn("Doe");
        when(workloadEventMessage.isActive()).thenReturn(true);
        when(workloadEventMessage.getTrainingDate()).thenReturn(LocalDate.of(2024, 3, 10));
        when(workloadEventMessage.getTrainingDurationMinutes()).thenReturn(50);
        when(workloadEventMessage.getActionType()).thenReturn(ActionType.DELETE);

        TrainerTrainingSummaryDocument trainerTrainingSummaryDocument = document();
        trainerTrainingSummaryDocument.setYears(new ArrayList<>(List.of(
                yearSummary(2024, monthSummary(3, 30))
        )));

        when(trainerTrainingSummaryRepository.findByTrainerUsername("trainer.u"))
                .thenReturn(Optional.of(trainerTrainingSummaryDocument));
        when(trainerTrainingSummaryRepository.save(any(TrainerTrainingSummaryDocument.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        trainerTrainingSummaryService.applyEvent(workloadEventMessage);

        ArgumentCaptor<TrainerTrainingSummaryDocument> captor =
                ArgumentCaptor.forClass(TrainerTrainingSummaryDocument.class);

        verify(trainerTrainingSummaryRepository).save(captor.capture());

        TrainerTrainingSummaryDocument savedTrainerTrainingSummaryDocument = captor.getValue();
        assertEquals(0, savedTrainerTrainingSummaryDocument.getYears().getFirst().getMonths().getFirst().getTrainingsSummaryDurationInMinutes());
    }

    @Test
    void givenNegativeDuration_whenApplyEvent_thenThrowsAndDoesNotSave() {
        WorkloadEventMessage workloadEventMessage = mock(WorkloadEventMessage.class);
        when(workloadEventMessage.getTrainerUsername()).thenReturn("trainer.u");
        when(workloadEventMessage.getTrainerFirstName()).thenReturn("John");
        when(workloadEventMessage.getTrainerLastName()).thenReturn("Doe");
        when(workloadEventMessage.isActive()).thenReturn(true);
        when(workloadEventMessage.getTrainingDate()).thenReturn(LocalDate.of(2024, 3, 10));
        when(workloadEventMessage.getTrainingDurationMinutes()).thenReturn(-1);
        when(workloadEventMessage.getActionType()).thenReturn(ActionType.ADD);

        when(trainerTrainingSummaryRepository.findByTrainerUsername("trainer.u"))
                .thenReturn(Optional.of(document()));

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> trainerTrainingSummaryService.applyEvent(workloadEventMessage));

        assertEquals("trainingDurationMinutes must be >= 0", ex.getMessage());

        verify(trainerTrainingSummaryRepository).findByTrainerUsername("trainer.u");
        verify(trainerTrainingSummaryRepository, never()).save(any());
    }

    @Test
    void givenMissingTrainer_whenGetTrainerMonthlySummary_thenThrowsTrainerNotFound() {
        when(trainerTrainingSummaryRepository.findByTrainerUsername("missing"))
                .thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class,
                () -> trainerTrainingSummaryService.getTrainerMonthlySummary("missing"));

        verify(trainerTrainingSummaryRepository).findByTrainerUsername("missing");
        verifyNoMoreInteractions(trainerTrainingSummaryRepository);
    }

    @Test
    void givenTrainerDocument_whenGetTrainerMonthlySummary_thenBuildsResponse() {
        TrainerTrainingSummaryDocument trainerTrainingSummaryDocument = TrainerTrainingSummaryDocument.builder()
                .trainerUsername("trainer.u")
                .trainerFirstName("John")
                .trainerLastName("Doe")
                .trainerStatus(true)
                .years(List.of(
                        yearSummary(2024,
                                monthSummary(1, 120),
                                monthSummary(2, 60)),
                        yearSummary(2025,
                                monthSummary(1, 30))
                ))
                .build();

        when(trainerTrainingSummaryRepository.findByTrainerUsername("trainer.u"))
                .thenReturn(Optional.of(trainerTrainingSummaryDocument));

        MonthlyWorkloadResponse response = trainerTrainingSummaryService.getTrainerMonthlySummary("trainer.u");

        assertNotNull(response);
        assertEquals("trainer.u", response.getTrainerUsername());
        assertEquals("John", response.getTrainerFirstName());
        assertEquals("Doe", response.getTrainerLastName());
        assertTrue(response.isTrainerStatus());

        List<YearSummary> years = response.getYears();
        assertEquals(2, years.size());

        YearSummary y2024 = years.getFirst();
        assertEquals(2024, y2024.getYear());
        assertEquals(2, y2024.getMonths().size());
        assertEquals(1, y2024.getMonths().get(0).getMonth());
        assertEquals(120, y2024.getMonths().get(0).getTrainingSummaryDurationInMinutes());
        assertEquals(2, y2024.getMonths().get(1).getMonth());
        assertEquals(60, y2024.getMonths().get(1).getTrainingSummaryDurationInMinutes());

        YearSummary y2025 = years.get(1);
        assertEquals(2025, y2025.getYear());
        assertEquals(1, y2025.getMonths().size());
        assertEquals(1, y2025.getMonths().getFirst().getMonth());
        assertEquals(30, y2025.getMonths().getFirst().getTrainingSummaryDurationInMinutes());

        verify(trainerTrainingSummaryRepository).findByTrainerUsername("trainer.u");
        verifyNoMoreInteractions(trainerTrainingSummaryRepository);
    }
}