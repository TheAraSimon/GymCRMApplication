package com.example.gymyou.facade;

import com.example.gymyou.model.Trainee;
import com.example.gymyou.model.Trainer;
import com.example.gymyou.model.Training;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.service.TraineeService;
import com.example.gymyou.service.TrainerService;
import com.example.gymyou.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class GymFacadeTest {
    private TraineeService traineeService;
    private TrainerService trainerService;
    private TrainingService trainingService;

    private GymFacade facade;

    @BeforeEach
    void setUp() {
        traineeService = mock(TraineeService.class);
        trainerService = mock(TrainerService.class);
        trainingService = mock(TrainingService.class);
        facade = new GymFacade(traineeService, trainerService, trainingService);
    }

    // Trainee

    @Test
    void createTrainee_delegatesToService_andReturnsValue() {
        LocalDate dateOfBirth = LocalDate.of(2000, 1, 2);
        Trainee expectedTrainee = new Trainee();
        when(traineeService.create("Peter", "Parker", dateOfBirth, "NY")).thenReturn(expectedTrainee);

        Trainee result = facade.createTrainee("Peter", "Parker", dateOfBirth, "NY");

        assertSame(expectedTrainee, result);
        verify(traineeService).create(eq("Peter"), eq("Parker"), eq(dateOfBirth), eq("NY"));
        verifyNoInteractions(trainerService, trainingService);
    }

    @Test
    void updateTrainee_passesAllFields_andReturnsValue() {
        LocalDate dateOfBirth = LocalDate.of(1999, 12, 31);
        Trainee expectedTrainee = new Trainee();
        when(traineeService.update("user", "First", "Last", dateOfBirth, "Addr", true)).thenReturn(expectedTrainee);

        Trainee result = facade.updateTrainee("user", "First", "Last", dateOfBirth, "Addr", true);

        assertSame(expectedTrainee, result);
        verify(traineeService).update(eq("user"), eq("First"), eq("Last"), eq(dateOfBirth), eq("Addr"), eq(true));
        verifyNoInteractions(trainerService, trainingService);
    }

    @Test
    void selectTrainee_delegates_andReturnsValue() {
        Trainee expectedTrainee = new Trainee();
        when(traineeService.select("user")).thenReturn(expectedTrainee);

        Trainee result = facade.selectTrainee("user");

        assertSame(expectedTrainee, result);
        verify(traineeService).select(eq("user"));
        verifyNoInteractions(trainerService, trainingService);
    }

    @Test
    void deleteTrainee_delegates() {
        doNothing().when(traineeService).delete("user");

        facade.deleteTrainee("user");

        verify(traineeService).delete(eq("user"));
        verifyNoInteractions(trainerService, trainingService);
    }

    @Test
    void selectTrainee_propagatesException_fromService() {
        when(traineeService.select("bad")).thenThrow(new RuntimeException("exception"));

        RuntimeException e = assertThrows(RuntimeException.class, () -> facade.selectTrainee("bad"));
        assertEquals("exception", e.getMessage());

        verify(traineeService).select(eq("bad"));
        verifyNoInteractions(trainerService, trainingService);
    }

    // Trainer

    @Test
    void createTrainer_delegates_andReturnsValue() {
        Trainer expectedTrainer = new Trainer();
        when(trainerService.create("Alex", "Ronaldo", TrainingTypeName.FITNESS)).thenReturn(expectedTrainer);

        Trainer result = facade.createTrainer("Alex", "Ronaldo", TrainingTypeName.FITNESS);

        assertSame(expectedTrainer, result);
        verify(trainerService).create(eq("Alex"), eq("Ronaldo"), eq(TrainingTypeName.FITNESS));
        verifyNoInteractions(traineeService, trainingService);
    }

    @Test
    void updateTrainer_delegates_andReturnsValue() {
        Trainer expectedTrainer = new Trainer();
        when(trainerService.update("trainer.user", "Alex", "Ronaldo", TrainingTypeName.YOGA, false)).thenReturn(expectedTrainer);

        Trainer result = facade.updateTrainer("trainer.user", "Alex", "Ronaldo", TrainingTypeName.YOGA, false);

        assertSame(expectedTrainer, result);
        verify(trainerService).update(eq("trainer.user"), eq("Alex"), eq("Ronaldo"), eq(TrainingTypeName.YOGA), eq(false));
        verifyNoInteractions(traineeService, trainingService);
    }

    @Test
    void selectTrainer_delegates_andReturnsValue() {
        Trainer expectedTrainer = new Trainer();
        when(trainerService.select("trainer.user")).thenReturn(expectedTrainer);

        Trainer result = facade.selectTrainer("trainer.user");

        assertSame(expectedTrainer, result);
        verify(trainerService).select(eq("trainer.user"));
        verifyNoInteractions(traineeService, trainingService);
    }

    // Training

    @Test
    void createTraining_delegates_andReturnsValue() {
        LocalDate whenDate = LocalDate.of(2025, 1, 1);
        Training expectedTraining = new Training();
        when(trainingService.create("trainee.u", "trainer.u", "Cardio", whenDate, TrainingTypeName.RESISTANCE, 60))
                .thenReturn(expectedTraining);

        Training result = facade.createTraining("trainee.u", "trainer.u", "Cardio", whenDate, TrainingTypeName.RESISTANCE, 60);

        assertSame(expectedTraining, result);
        verify(trainingService).create(eq("trainee.u"), eq("trainer.u"), eq("Cardio"),
                eq(whenDate), eq(TrainingTypeName.RESISTANCE), eq(60));
        verifyNoInteractions(traineeService, trainerService);
    }

    @Test
    void selectTraining_delegates_andReturnsValue() {
        Training expectedTraining = new Training();
        when(trainingService.select(42L)).thenReturn(expectedTraining);

        Training result = facade.selectTraining(42L);

        assertSame(expectedTraining, result);
        verify(trainingService).select(eq(42L));
        verifyNoInteractions(traineeService, trainerService);
    }
}
