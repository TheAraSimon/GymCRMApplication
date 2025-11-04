package com.example.gymyou.util;

import com.example.gymyou.facade.GymFacade;
import com.example.gymyou.model.TrainingType;
import com.example.gymyou.model.TrainingTypeName;
import com.example.gymyou.repository.TrainingTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.env.Environment;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CsvFacadeSeederTest {
    private Environment environment;
    private ResourceLoader resourceLoader;

    private CsvFacadeSeeder seeder;

    @BeforeEach
    void setUp() {
        environment = mock(Environment.class);
        resourceLoader = mock(ResourceLoader.class);
        seeder = new CsvFacadeSeeder(environment, resourceLoader);
    }

    // Helpers

    private void stubCsvBase(String base) {
        when(environment.getProperty(eq("app.seed.csv.dir"), eq("classpath:/seed/"))).thenReturn(base);
    }

    private void stubEnabled(boolean enabled) {
        when(environment.getProperty(eq("app.seed.csv.enabled"),
                eq(Boolean.class), eq(true))).thenReturn(enabled);
    }

    // TrainingTypeRepository

    @Test
    void postProcessAfterInitialization_seedsTrainingTypes_whenEmpty() {
        TrainingTypeRepository trainingTypeRepository = mock(TrainingTypeRepository.class);
        when(trainingTypeRepository.findAll()).thenReturn(Collections.emptyList());

        seeder.postProcessAfterInitialization(trainingTypeRepository, "trainingTypeRepository");

        verify(trainingTypeRepository, times(TrainingTypeName.values().length)).save(any(TrainingType.class));
        verify(trainingTypeRepository, atLeastOnce()).findAll();
    }

    @Test
    void postProcessAfterInitialization_skipsTrainingTypes_whenAlreadyPresent() {
        TrainingTypeRepository trainingTypeRepository = mock(TrainingTypeRepository.class);
        when(trainingTypeRepository.findAll()).thenReturn(List.of(new TrainingType()));

        seeder.postProcessAfterInitialization(trainingTypeRepository, "trainingTypeRepository");

        verify(trainingTypeRepository, never()).save(any());
        verify(trainingTypeRepository).findAll();
    }

    // GymFacade

    @Test
    void postProcessAfterInitialization_seedsFromCsv_whenEnabled_andResourcesExist() throws Exception {
        GymFacade gymFacade = mock(GymFacade.class);
        stubEnabled(true);
        stubCsvBase("mem:/");

        // trainees.csv
        Resource traineesResource = mock(Resource.class);
        String traineesCsv =
                "firstName,lastName,dateOfBirth,address\n" +
                        "Peter,Parker,2000-01-02,NYC\n" +
                        " ,Blank,2001-01-01,Addr   \n";
        doReturn(true).when(traineesResource).exists();
        doReturn(new ByteArrayInputStream(traineesCsv.getBytes(StandardCharsets.UTF_8)))
                .when(traineesResource).getInputStream();
        when(resourceLoader.getResource("mem:/trainees.csv")).thenReturn(traineesResource);

        // trainers.csv
        Resource trainersResource = mock(Resource.class);
        String trainersCsv =
                "firstName,lastName,specialization\n" +
                        "Alex,Ronaldo,fitness\n" +
                        "Bad,Row,NOT_A_TYPE\n";
        doReturn(true).when(trainersResource).exists();
        doReturn(new ByteArrayInputStream(trainersCsv.getBytes(StandardCharsets.UTF_8)))
                .when(trainersResource).getInputStream();
        when(resourceLoader.getResource("mem:/trainers.csv")).thenReturn(trainersResource);

        // trainings.csv
        Resource trainingsRes = mock(Resource.class);
        String trainingsCsv =
                "traineeUsername,trainerUsername,trainingName,trainingDate,trainingType,trainingDurationMinutes\n" +
                        "Peter.Parker,Alex.Ronaldo,Cardio,2025-11-15,RESISTANCE,60\n" +
                        "Peter.Parker,Lionel.Nessi,LIFTING,2025-11-25,fitness,50\n";
        doReturn(true).when(trainingsRes).exists();
        doReturn(new ByteArrayInputStream(trainingsCsv.getBytes(StandardCharsets.UTF_8)))
                .when(trainingsRes).getInputStream();
        when(resourceLoader.getResource("mem:/trainings.csv")).thenReturn(trainingsRes);

        seeder.postProcessAfterInitialization(gymFacade, "gymFacade");

        verify(gymFacade, times(1)).createTrainee(
                eq("Peter"), eq("Parker"),
                eq(LocalDate.of(2000, 1, 2)),
                eq("NYC")
        );

        verify(gymFacade, times(1)).createTrainer(
                eq("Alex"), eq("Ronaldo"),
                eq(TrainingTypeName.FITNESS)
        );

        verify(gymFacade, times(1)).createTraining(
                eq("Peter.Parker"), eq("Alex.Ronaldo"),
                eq("Cardio"), eq(LocalDate.of(2025, 11, 15)),
                eq(TrainingTypeName.RESISTANCE), eq(60)
        );

        verify(gymFacade, times(1)).createTraining(
                eq("Peter.Parker"), eq("Lionel.Nessi"),
                eq("LIFTING"), eq(LocalDate.of(2025, 11, 25)),
                eq(TrainingTypeName.FITNESS), eq(50)
        );
    }

    @Test
    void postProcessAfterInitialization_doesNothing_whenDisabled() {
        GymFacade gymFacade = mock(GymFacade.class);
        stubEnabled(false);

        seeder.postProcessAfterInitialization(gymFacade, "gymFacade");

        verifyNoInteractions(gymFacade);
        verify(resourceLoader, never()).getResource(anyString());
    }

    @Test
    void postProcessAfterInitialization_doesNothing_whenResourcesMissing() {
        GymFacade gymFacade = mock(GymFacade.class);
        stubEnabled(true);
        stubCsvBase("mem:/");

        Resource r1 = mock(Resource.class);
        Resource r2 = mock(Resource.class);
        Resource r3 = mock(Resource.class);

        doReturn(false).when(r1).exists();
        doReturn(false).when(r2).exists();
        doReturn(false).when(r3).exists();

        when(resourceLoader.getResource("mem:/trainees.csv")).thenReturn(r1);
        when(resourceLoader.getResource("mem:/trainers.csv")).thenReturn(r2);
        when(resourceLoader.getResource("mem:/trainings.csv")).thenReturn(r3);

        seeder.postProcessAfterInitialization(gymFacade, "gymFacade");

        verifyNoInteractions(gymFacade);
    }

    @Test
    void postProcessAfterInitialization_handlesReadError_andPreventsSecondRun() throws Exception {
        GymFacade gymFacade = mock(GymFacade.class);
        stubEnabled(true);
        stubCsvBase("mem:/");

        Resource badTrainees = mock(Resource.class);
        doReturn(true).when(badTrainees).exists();
        doThrow(new RuntimeException("exception")).when(badTrainees).getInputStream();

        Resource missing = mock(Resource.class);
        doReturn(false).when(missing).exists();

        when(resourceLoader.getResource("mem:/trainees.csv")).thenReturn(badTrainees);
        when(resourceLoader.getResource("mem:/trainers.csv")).thenReturn(missing);
        when(resourceLoader.getResource("mem:/trainings.csv")).thenReturn(missing);

        assertDoesNotThrow(() -> seeder.postProcessAfterInitialization(gymFacade, "gymFacade"));
        verifyNoInteractions(gymFacade);

        reset(resourceLoader, gymFacade);
        stubEnabled(true);
        stubCsvBase("mem:/");

        Resource missing2 = mock(Resource.class);
        doReturn(false).when(missing2).exists();
        when(resourceLoader.getResource(anyString())).thenReturn(missing2);

        seeder.postProcessAfterInitialization(gymFacade, "gymFacade");
        verifyNoInteractions(gymFacade);
    }

    @Test
    void postProcessAfterInitialization_runsOnlyOnce_whenCalledTwice() throws Exception {
        GymFacade gymFacade = mock(GymFacade.class);
        stubEnabled(true);
        stubCsvBase("mem:/");

        Resource traineesResource = mock(Resource.class);
        String traineesCsv = "firstName,lastName,dateOfBirth,address\nJohn,Doe,1990-01-01,Addr\n";
        doReturn(true).when(traineesResource).exists();
        doReturn(new ByteArrayInputStream(traineesCsv.getBytes(StandardCharsets.UTF_8)))
                .when(traineesResource).getInputStream();
        when(resourceLoader.getResource("mem:/trainees.csv")).thenReturn(traineesResource);

        Resource trainersResource = mock(Resource.class);
        String trainersCsv = "firstName,lastName,specialization\nAnn,Lee,STRETCHING\n";
        doReturn(true).when(trainersResource).exists();
        doReturn(new ByteArrayInputStream(trainersCsv.getBytes(StandardCharsets.UTF_8)))
                .when(trainersResource).getInputStream();
        when(resourceLoader.getResource("mem:/trainers.csv")).thenReturn(trainersResource);

        Resource trainingsResource = mock(Resource.class);
        String trainingsCsv =
                "traineeUsername,trainerUsername,trainingName,trainingDate,trainingType,trainingDurationMinutes\n" +
                        "John.Doe,Ann.Lee,Stretch,2024-10-10,STRETCHING,30\n";
        doReturn(true).when(trainingsResource).exists();
        doReturn(new ByteArrayInputStream(trainingsCsv.getBytes(StandardCharsets.UTF_8)))
                .when(trainingsResource).getInputStream();
        when(resourceLoader.getResource("mem:/trainings.csv")).thenReturn(trainingsResource);

        seeder.postProcessAfterInitialization(gymFacade, "gymFacade");
        verify(gymFacade, times(1)).createTrainee(eq("John"), eq("Doe"),
                eq(LocalDate.of(1990, 1, 1)), eq("Addr"));
        verify(gymFacade, times(1)).createTrainer(eq("Ann"), eq("Lee"),
                eq(TrainingTypeName.STRETCHING));
        verify(gymFacade, times(1)).createTraining(
                eq("John.Doe"), eq("Ann.Lee"), eq("Stretch"),
                eq(LocalDate.of(2024, 10, 10)), eq(TrainingTypeName.STRETCHING), eq(30)
        );

        clearInvocations(gymFacade);
        seeder.postProcessAfterInitialization(gymFacade, "gymFacade");
        verifyNoInteractions(gymFacade);
    }
}
