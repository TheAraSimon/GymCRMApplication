//package com.example.gymyou.util;
//
//import com.example.gymyou.exception.ReadingCSVException;
//import com.example.gymyou.model.TrainingTypeName;
//import com.example.gymyou.service.trainee.TraineeService;
//import com.example.gymyou.service.trainer.TrainerService;
//import com.example.gymyou.service.training.TrainingService;
//import com.example.gymyou.service.training.TrainingServiceWithoutPassword;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.core.io.Resource;
//import org.springframework.core.io.ResourceLoader;
//
//import java.io.ByteArrayInputStream;
//import java.nio.charset.StandardCharsets;
//import java.time.LocalDate;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//public class CsvSeederTest {
//    private ResourceLoader resourceLoader;
//
//    @BeforeEach
//    void setUp() {
//        resourceLoader = mock(ResourceLoader.class);
//    }
//
//    private CsvSeeder seeder(boolean enabled, String base) {
//        return new CsvSeeder(resourceLoader, enabled, base);
//    }
//
//    // Helpers
//
//    private Resource csvResource(String content) throws Exception {
//        Resource resource = mock(Resource.class);
//        doReturn(true).when(resource).exists();
//        doReturn(new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)))
//                .when(resource).getInputStream();
//        return resource;
//    }
//
//    private Resource missingResource() {
//        Resource resource = mock(Resource.class);
//        doReturn(false).when(resource).exists();
//        return resource;
//    }
//
//    private Resource throwingResource(RuntimeException e) throws Exception {
//        Resource resource = mock(Resource.class);
//        doReturn(true).when(resource).exists();
//        doThrow(e).when(resource).getInputStream();
//        return resource;
//    }
//
//    @Test
//    void givenSeedingDisabled_whenPostProcess_afterAnyService_thenDoNothing() {
//        CsvSeeder csvSeeder = seeder(false, "mem:/");
//        TraineeService traineeService = mock(TraineeService.class);
//        TrainerService trainerService = mock(TrainerService.class);
//        TrainingService trainingService = mock(TrainingService.class);
//
//        assertDoesNotThrow(() -> csvSeeder.postProcessAfterInitialization(traineeService, "traineeService"));
//        assertDoesNotThrow(() -> csvSeeder.postProcessAfterInitialization(trainerService, "trainerService"));
//        assertDoesNotThrow(() -> csvSeeder.postProcessAfterInitialization(trainingService, "trainingService"));
//
//        verifyNoInteractions(resourceLoader, traineeService, trainerService, trainingService);
//    }
//
//    @Test
//    void givenValidTraineesCsv_whenPostProcess_onTraineeService_thenSeedsAllRows() throws Exception {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        TraineeService traineeService = mock(TraineeService.class);
//
//        String traineesCsv =
//                "firstName,lastName,dateOfBirth,address\n" +
//                        "Peter,Parker,2000-01-02,NYC\n" +
//                        "Ann,Lee,1995-03-04,Boston\n";
//        Resource traineesRes = csvResource(traineesCsv);
//        when(resourceLoader.getResource("mem:/trainees.csv")).thenReturn(traineesRes);
//
//        csvSeeder.postProcessAfterInitialization(traineeService, "traineeService");
//
//        verify(traineeService, times(1))
//                .create(eq("Peter"), eq("Parker"), eq(LocalDate.of(2000, 1, 2)), eq("NYC"));
//        verify(traineeService, times(1))
//                .create(eq("Ann"), eq("Lee"), eq(LocalDate.of(1995, 3, 4)), eq("Boston"));
//    }
//
//    @Test
//    void givenMissingTraineesCsv_whenPostProcess_onTraineeService_thenThrowReadingCSV() {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        TraineeService traineeService = mock(TraineeService.class);
//
//        Resource missing = missingResource();
//        when(resourceLoader.getResource("mem:/trainees.csv")).thenReturn(missing);
//
//        assertThrows(ReadingCSVException.class,
//                () -> csvSeeder.postProcessAfterInitialization(traineeService, "traineeService"));
//
//        verifyNoInteractions(traineeService);
//    }
//
//    @Test
//    void givenInvalidRowInTraineesCsv_whenPostProcess_onTraineeService_thenPartialCallThenThrow() throws Exception {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        TraineeService traineeService = mock(TraineeService.class);
//
//        String traineesCsv =
//                "firstName,lastName,dateOfBirth,address\n" +
//                        "Peter,Parker,2000-01-02,NYC\n" +
//                        " ,Blank,2001-01-01,Addr\n";
//        Resource traineesRes = csvResource(traineesCsv);
//        when(resourceLoader.getResource("mem:/trainees.csv")).thenReturn(traineesRes);
//
//        assertThrows(ReadingCSVException.class,
//                () -> csvSeeder.postProcessAfterInitialization(traineeService, "traineeService"));
//
//        verify(traineeService, times(1))
//                .create(eq("Peter"), eq("Parker"), eq(LocalDate.of(2000, 1, 2)), eq("NYC"));
//    }
//
//    @Test
//    void givenReadErrorForTrainees_whenPostProcess_onTraineeService_thenThrowReadingCSV() throws Exception {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        TraineeService traineeService = mock(TraineeService.class);
//
//        Resource boom = throwingResource(new RuntimeException("boom"));
//        when(resourceLoader.getResource("mem:/trainees.csv")).thenReturn(boom);
//
//        assertThrows(ReadingCSVException.class,
//                () -> csvSeeder.postProcessAfterInitialization(traineeService, "traineeService"));
//
//        verifyNoInteractions(traineeService);
//    }
//
//    @Test
//    void givenValidTrainersCsv_whenPostProcess_onTrainerService_thenSeedsAllRows() throws Exception {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        TrainerService trainerService = mock(TrainerService.class);
//
//        String trainersCsv =
//                "firstName,lastName,specialization\n" +
//                        "Alex,Ronaldo,fitness\n" +
//                        "Ann,Lee,STRETCHING\n";
//        Resource trainersRes = csvResource(trainersCsv);
//        when(resourceLoader.getResource("mem:/trainers.csv")).thenReturn(trainersRes);
//
//        csvSeeder.postProcessAfterInitialization(trainerService, "trainerService");
//
//        verify(trainerService, times(1))
//                .create(eq("Alex"), eq("Ronaldo"), eq(TrainingTypeName.FITNESS));
//        verify(trainerService, times(1))
//                .create(eq("Ann"), eq("Lee"), eq(TrainingTypeName.STRETCHING));
//    }
//
//    @Test
//    void givenInvalidTrainerRow_whenPostProcess_onTrainerService_thenPartialCallThenThrow() throws Exception {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        TrainerService trainerService = mock(TrainerService.class);
//
//        String trainersCsv =
//                "firstName,lastName,specialization\n" +
//                        "Alex,Ronaldo,fitness\n" +
//                        "Bad,Row,NOT_A_TYPE\n";
//        Resource trainersRes = csvResource(trainersCsv);
//        when(resourceLoader.getResource("mem:/trainers.csv")).thenReturn(trainersRes);
//
//        assertThrows(ReadingCSVException.class,
//                () -> csvSeeder.postProcessAfterInitialization(trainerService, "trainerService"));
//
//        verify(trainerService, times(1))
//                .create(eq("Alex"), eq("Ronaldo"), eq(TrainingTypeName.FITNESS));
//    }
//
//    @Test
//    void givenMissingTrainersCsv_whenPostProcess_onTrainerService_thenThrowReadingCSV() {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        TrainerService trainerService = mock(TrainerService.class);
//
//        Resource missing = missingResource();
//        when(resourceLoader.getResource("mem:/trainers.csv")).thenReturn(missing);
//
//        assertThrows(ReadingCSVException.class,
//                () -> csvSeeder.postProcessAfterInitialization(trainerService, "trainerService"));
//
//        verifyNoInteractions(trainerService);
//    }
//
//    @Test
//    void givenValidTrainingsCsv_whenPostProcess_onTrainingService_thenSeedsAllRows() throws Exception {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        TrainingServiceWithoutPassword trainingServiceWithoutPassword = mock(TrainingServiceWithoutPassword.class);
//
//        String trainingsCsv =
//                "traineeUsername,trainerUsername,trainingName,trainingDate,trainingType,trainingDurationMinutes\n" +
//                        "Peter.Parker,Alex.Ronaldo,Cardio,2025-11-15,RESISTANCE,60\n" +
//                        "Peter.Parker,Ann.Lee,Lift,2025-11-25,fitness,50\n";
//        Resource trainingsRes = csvResource(trainingsCsv);
//        when(resourceLoader.getResource("mem:/trainings.csv")).thenReturn(trainingsRes);
//
//        csvSeeder.postProcessAfterInitialization(trainingServiceWithoutPassword, "trainingService");
//
//        verify(trainingServiceWithoutPassword, times(1)).create(
//                eq("Peter.Parker"), eq("Alex.Ronaldo"),
//                eq("Cardio"), eq(LocalDate.of(2025, 11, 15)),
//                eq(TrainingTypeName.RESISTANCE), eq(60)
//        );
//        verify(trainingServiceWithoutPassword, times(1)).create(
//                eq("Peter.Parker"), eq("Ann.Lee"),
//                eq("Lift"), eq(LocalDate.of(2025, 11, 25)),
//                eq(TrainingTypeName.FITNESS), eq(50)
//        );
//    }
//
//    @Test
//    void givenMissingTrainingsCsv_whenPostProcess_onTrainingService_thenThrowReadingCSV() {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        TrainingServiceWithoutPassword trainingServiceWithoutPassword = mock(TrainingServiceWithoutPassword.class);
//
//        Resource missing = missingResource();
//        when(resourceLoader.getResource("mem:/trainings.csv")).thenReturn(missing);
//
//        assertThrows(ReadingCSVException.class,
//                () -> csvSeeder.postProcessAfterInitialization(trainingServiceWithoutPassword, "trainingService"));
//
//        verifyNoInteractions(trainingServiceWithoutPassword);
//    }
//
//    @Test
//    void givenInvalidTrainingRow_whenPostProcess_onTrainingService_thenThrowReadingCSV() throws Exception {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        TrainingServiceWithoutPassword trainingServiceWithoutPassword = mock(TrainingServiceWithoutPassword.class);
//
//        String trainingsCsv =
//                "traineeUsername,trainerUsername,trainingName,trainingDate,trainingType,trainingDurationMinutes\n" +
//                        "user1,coach1,Cardio,INVALID_DATE,RESISTANCE,60\n";
//        Resource trainingsRes = csvResource(trainingsCsv);
//        when(resourceLoader.getResource("mem:/trainings.csv")).thenReturn(trainingsRes);
//
//        assertThrows(ReadingCSVException.class,
//                () -> csvSeeder.postProcessAfterInitialization(trainingServiceWithoutPassword, "trainingService"));
//
//        verifyNoInteractions(trainingServiceWithoutPassword);
//    }
//
//    @Test
//    void givenNonServiceBean_whenPostProcess_thenIgnored() {
//        CsvSeeder csvSeeder = seeder(true, "mem:/");
//        Object someBean = new Object();
//
//        assertSame(someBean, csvSeeder.postProcessAfterInitialization(someBean, "someBean"));
//        verifyNoInteractions(resourceLoader);
//    }
//}
