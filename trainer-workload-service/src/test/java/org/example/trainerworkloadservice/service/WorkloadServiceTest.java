package org.example.trainerworkloadservice.service;

import org.example.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import org.example.trainerworkloadservice.dto.WorkloadEventRequest;
import org.example.trainerworkloadservice.dto.YearSummary;
import org.example.trainerworkloadservice.entity.TrainerEntity;
import org.example.trainerworkloadservice.entity.TrainerMonthlySummaryEntity;
import org.example.trainerworkloadservice.exception.TrainerNotFoundException;
import org.example.trainerworkloadservice.repository.TrainerMonthlySummaryRepository;
import org.example.trainerworkloadservice.repository.TrainerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WorkloadServiceTest {

    @Mock private TrainerRepository trainerRepository;
    @Mock private TrainerMonthlySummaryRepository trainerMonthlySummaryRepository;

    private WorkloadService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new WorkloadService(trainerRepository, trainerMonthlySummaryRepository);
    }

    private TrainerEntity trainer() {
        TrainerEntity t = new TrainerEntity();
        t.setUsername("trainer.u");
        t.setFirstName("Old");
        t.setLastName("Name");
        t.setActive(false);
        return t;
    }

    private TrainerMonthlySummaryEntity summary(TrainerEntity trainer, int total) {
        TrainerMonthlySummaryEntity e = new TrainerMonthlySummaryEntity();
        e.setTrainer(trainer);
        e.setYear(2024);
        e.setMonth(3);
        e.setTotalMinutes(total);
        return e;
    }

    @Test
    void givenExistingTrainerAndNoSummary_whenApplyAdd_thenCreatesSummaryAndSaves() {
        WorkloadEventRequest req = mock(WorkloadEventRequest.class);
        when(req.getTrainerUsername()).thenReturn("trainer.u");
        when(req.getTrainerFirstName()).thenReturn("John");
        when(req.getTrainerLastName()).thenReturn("Doe");
        when(req.isActive()).thenReturn(true);
        when(req.getTrainingDate()).thenReturn(LocalDate.of(2024, 3, 10));
        when(req.getTrainingDurationMinutes()).thenReturn(45);
        when(req.getActionType()).thenReturn(org.example.trainerworkloadservice.dto.ActionType.ADD);

        TrainerEntity existing = trainer();
        when(trainerRepository.findById("trainer.u")).thenReturn(Optional.of(existing));
        when(trainerRepository.save(any(TrainerEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        when(trainerMonthlySummaryRepository.findByTrainer_UsernameAndYearAndMonth("trainer.u", 2024, 3))
                .thenReturn(Optional.empty());
        when(trainerMonthlySummaryRepository.save(any(TrainerMonthlySummaryEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        service.applyEvent(req);

        ArgumentCaptor<TrainerEntity> trainerCaptor = ArgumentCaptor.forClass(TrainerEntity.class);
        verify(trainerRepository).save(trainerCaptor.capture());
        TrainerEntity savedTrainer = trainerCaptor.getValue();
        assertEquals("trainer.u", savedTrainer.getUsername());
        assertEquals("John", savedTrainer.getFirstName());
        assertEquals("Doe", savedTrainer.getLastName());
        assertTrue(savedTrainer.isActive());

        ArgumentCaptor<TrainerMonthlySummaryEntity> summaryCaptor = ArgumentCaptor.forClass(TrainerMonthlySummaryEntity.class);
        verify(trainerMonthlySummaryRepository).save(summaryCaptor.capture());
        TrainerMonthlySummaryEntity savedSummary = summaryCaptor.getValue();
        assertEquals("trainer.u", savedSummary.getTrainer().getUsername());
        assertEquals(2024, savedSummary.getYear());
        assertEquals(3, savedSummary.getMonth());
        assertEquals(45, savedSummary.getTotalMinutes());

        verify(trainerRepository).findById("trainer.u");
        verify(trainerMonthlySummaryRepository).findByTrainer_UsernameAndYearAndMonth("trainer.u", 2024, 3);

        verifyNoMoreInteractions(trainerRepository, trainerMonthlySummaryRepository);
    }

    @Test
    void givenMissingTrainer_whenApplyAdd_thenCreatesTrainerAndSaves() {
        WorkloadEventRequest req = mock(WorkloadEventRequest.class);
        when(req.getTrainerUsername()).thenReturn("new.u");
        when(req.getTrainerFirstName()).thenReturn("New");
        when(req.getTrainerLastName()).thenReturn("Trainer");
        when(req.isActive()).thenReturn(true);
        when(req.getTrainingDate()).thenReturn(LocalDate.of(2024, 1, 1));
        when(req.getTrainingDurationMinutes()).thenReturn(30);
        when(req.getActionType()).thenReturn(org.example.trainerworkloadservice.dto.ActionType.ADD);

        when(trainerRepository.findById("new.u")).thenReturn(Optional.empty());
        when(trainerRepository.save(any(TrainerEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        when(trainerMonthlySummaryRepository.findByTrainer_UsernameAndYearAndMonth("new.u", 2024, 1))
                .thenReturn(Optional.empty());
        when(trainerMonthlySummaryRepository.save(any(TrainerMonthlySummaryEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        service.applyEvent(req);

        ArgumentCaptor<TrainerEntity> trainerCaptor = ArgumentCaptor.forClass(TrainerEntity.class);
        verify(trainerRepository).save(trainerCaptor.capture());
        TrainerEntity savedTrainer = trainerCaptor.getValue();
        assertEquals("new.u", savedTrainer.getUsername());
        assertEquals("New", savedTrainer.getFirstName());
        assertEquals("Trainer", savedTrainer.getLastName());
        assertTrue(savedTrainer.isActive());

        ArgumentCaptor<TrainerMonthlySummaryEntity> summaryCaptor = ArgumentCaptor.forClass(TrainerMonthlySummaryEntity.class);
        verify(trainerMonthlySummaryRepository).save(summaryCaptor.capture());
        TrainerMonthlySummaryEntity savedSummary = summaryCaptor.getValue();
        assertEquals(30, savedSummary.getTotalMinutes());
    }

    @Test
    void givenExistingSummary_whenApplyAdd_thenIncrementsTotal() {
        WorkloadEventRequest req = mock(WorkloadEventRequest.class);
        when(req.getTrainerUsername()).thenReturn("trainer.u");
        when(req.getTrainerFirstName()).thenReturn("John");
        when(req.getTrainerLastName()).thenReturn("Doe");
        when(req.isActive()).thenReturn(true);
        when(req.getTrainingDate()).thenReturn(LocalDate.of(2024, 3, 10));
        when(req.getTrainingDurationMinutes()).thenReturn(20);
        when(req.getActionType()).thenReturn(org.example.trainerworkloadservice.dto.ActionType.ADD);

        TrainerEntity trainer = trainer();
        when(trainerRepository.findById("trainer.u")).thenReturn(Optional.of(trainer));
        when(trainerRepository.save(any(TrainerEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        TrainerMonthlySummaryEntity existingSummary = summary(trainer, 100);
        when(trainerMonthlySummaryRepository.findByTrainer_UsernameAndYearAndMonth("trainer.u", 2024, 3))
                .thenReturn(Optional.of(existingSummary));
        when(trainerMonthlySummaryRepository.save(any(TrainerMonthlySummaryEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        service.applyEvent(req);

        ArgumentCaptor<TrainerMonthlySummaryEntity> summaryCaptor = ArgumentCaptor.forClass(TrainerMonthlySummaryEntity.class);
        verify(trainerMonthlySummaryRepository).save(summaryCaptor.capture());
        assertEquals(120, summaryCaptor.getValue().getTotalMinutes());
    }

    @Test
    void givenExistingSummary_whenApplyDelete_thenDecrementsButNotBelowZero() {
        WorkloadEventRequest req = mock(WorkloadEventRequest.class);
        when(req.getTrainerUsername()).thenReturn("trainer.u");
        when(req.getTrainerFirstName()).thenReturn("John");
        when(req.getTrainerLastName()).thenReturn("Doe");
        when(req.isActive()).thenReturn(true);
        when(req.getTrainingDate()).thenReturn(LocalDate.of(2024, 3, 10));
        when(req.getTrainingDurationMinutes()).thenReturn(50);
        when(req.getActionType()).thenReturn(org.example.trainerworkloadservice.dto.ActionType.DELETE);

        TrainerEntity trainer = trainer();
        when(trainerRepository.findById("trainer.u")).thenReturn(Optional.of(trainer));
        when(trainerRepository.save(any(TrainerEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        TrainerMonthlySummaryEntity existingSummary = summary(trainer, 30);
        when(trainerMonthlySummaryRepository.findByTrainer_UsernameAndYearAndMonth("trainer.u", 2024, 3))
                .thenReturn(Optional.of(existingSummary));
        when(trainerMonthlySummaryRepository.save(any(TrainerMonthlySummaryEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        service.applyEvent(req);

        ArgumentCaptor<TrainerMonthlySummaryEntity> summaryCaptor = ArgumentCaptor.forClass(TrainerMonthlySummaryEntity.class);
        verify(trainerMonthlySummaryRepository).save(summaryCaptor.capture());
        assertEquals(0, summaryCaptor.getValue().getTotalMinutes());
    }

    @Test
    void givenNegativeDuration_whenApplyEvent_thenThrowsAndDoesNotSaveSummary() {
        WorkloadEventRequest req = mock(WorkloadEventRequest.class);
        when(req.getTrainerUsername()).thenReturn("trainer.u");
        when(req.getTrainerFirstName()).thenReturn("John");
        when(req.getTrainerLastName()).thenReturn("Doe");
        when(req.isActive()).thenReturn(true);
        when(req.getTrainingDate()).thenReturn(LocalDate.of(2024, 3, 10));
        when(req.getTrainingDurationMinutes()).thenReturn(-1);

        TrainerEntity trainer = trainer();
        when(trainerRepository.findById("trainer.u")).thenReturn(Optional.of(trainer));
        when(trainerRepository.save(any(TrainerEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        when(trainerMonthlySummaryRepository.findByTrainer_UsernameAndYearAndMonth("trainer.u", 2024, 3))
                .thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.applyEvent(req));
        assertEquals("trainingDurationMinutes must be >= 0", ex.getMessage());

        verify(trainerRepository).save(any(TrainerEntity.class));
        verify(trainerMonthlySummaryRepository, never()).save(any(TrainerMonthlySummaryEntity.class));
    }

    @Test
    void givenMissingTrainer_whenGetTrainerMonthlySummary_thenThrowsTrainerNotFound() {
        when(trainerRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(TrainerNotFoundException.class, () -> service.getTrainerMonthlySummary("missing"));

        verify(trainerRepository).findById("missing");
        verifyNoInteractions(trainerMonthlySummaryRepository);
    }

    @Test
    void givenTrainerAndRows_whenGetTrainerMonthlySummary_thenGroupsByYearAndBuildsResponse() {
        TrainerEntity trainer = trainer();
        trainer.setFirstName("John");
        trainer.setLastName("Doe");
        trainer.setActive(true);

        when(trainerRepository.findById("trainer.u")).thenReturn(Optional.of(trainer));

        List<Object[]> rows = List.of(
                new Object[]{2024, 1, 120},
                new Object[]{2024, 2, 60},
                new Object[]{2025, 1, 30}
        );
        when(trainerMonthlySummaryRepository.findYearMonthTotals("trainer.u")).thenReturn(rows);

        MonthlyWorkloadResponse response = service.getTrainerMonthlySummary("trainer.u");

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

        verify(trainerRepository).findById("trainer.u");
        verify(trainerMonthlySummaryRepository).findYearMonthTotals("trainer.u");
        verifyNoMoreInteractions(trainerRepository, trainerMonthlySummaryRepository);
    }
}
