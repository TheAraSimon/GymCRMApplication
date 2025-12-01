//package com.example.gymyou.service.training;
//
//import com.example.gymyou.model.Training;
//import com.example.gymyou.model.TrainingTypeName;
//import com.example.gymyou.service.auth.UserAuthenticationService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.*;
//
//import java.time.LocalDate;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class TrainingServiceImplTest {
//    @Mock
//    private TrainingServiceWithoutPassword trainingServiceWithoutPassword;
//    @Mock
//    private UserAuthenticationService userAuthenticationService;
//    private TrainingServiceImpl service;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        service = new TrainingServiceImpl(trainingServiceWithoutPassword, userAuthenticationService);
//    }
//
//    private Training training(long id) {
//        Training training = new Training();
//        training.setId(id);
//        training.setTrainingName("Cardio");
//        training.setTrainingDate(LocalDate.of(2024, 1, 1));
//        training.setTrainingType(TrainingTypeName.STRETCHING);
//        training.setTrainingDurationMinutes(45);
//        return training;
//    }
//
//    @Test
//    void givenValidCredentials_whenCreate_thenAuthenticateAndDelegateToInnerService() {
//        String userUsername = "admin.user";
//        String userPassword = "pwd";
//        String traineeUsername = "trainee.u";
//        String trainerUsername = "trainer.u";
//        String trainingName = "Morning Cardio";
//        LocalDate date = LocalDate.of(2024, 1, 2);
//        TrainingTypeName trainingTypeName = TrainingTypeName.FITNESS;
//        int duration = 60;
//
//        Training expectedTraining = training(10L);
//        when(trainingServiceWithoutPassword.create(
//                traineeUsername, trainerUsername, trainingName, date, trainingTypeName, duration
//        )).thenReturn(expectedTraining);
//
//        Training result = service.create(
//                userUsername, userPassword,
//                traineeUsername, trainerUsername,
//                trainingName, date, trainingTypeName, duration
//        );
//
//        verify(userAuthenticationService).authenticateUser(userUsername, userPassword);
//
//        verify(trainingServiceWithoutPassword).create(
//                traineeUsername, trainerUsername, trainingName, date, trainingTypeName, duration
//        );
//
//        assertSame(expectedTraining, result);
//    }
//
//    @Test
//    void givenAuthenticationFails_whenCreate_thenDoNotCallInnerService() {
//        String userUsername = "admin.user";
//        String userPassword = "bad";
//
//        doThrow(new RuntimeException("auth failed"))
//                .when(userAuthenticationService)
//                .authenticateUser(userUsername, userPassword);
//
//        assertThrows(RuntimeException.class, () ->
//                service.create(
//                        userUsername, userPassword,
//                        "trn.u", "coach.u",
//                        "Cardio", LocalDate.now(),
//                        TrainingTypeName.FITNESS, 30
//                )
//        );
//
//        verify(trainingServiceWithoutPassword, never())
//                .create(anyString(), anyString(), anyString(), any(), any(), anyInt());
//    }
//
//    @Test
//    void givenValidCredentials_whenFindTraineeTrainings_thenAuthenticateAndDelegateToInnerService() {
//        String traineeUsername = "trainee.u";
//        String password = "pwd";
//
//        TraineeFilter traineeFilter = new TraineeFilter(
//                LocalDate.of(2024, 1, 1),
//                LocalDate.of(2024, 1, 31),
//                "Alex",
//                TrainingTypeName.STRETCHING
//        );
//
//        Training training1 = training(1L);
//        Training training2 = training(2L);
//
//        when(trainingServiceWithoutPassword.findTraineeTrainings(traineeUsername, traineeFilter))
//                .thenReturn(List.of(training1, training2));
//
//        List<Training> result = service.findTraineeTrainings(traineeUsername, password, traineeFilter);
//
//        verify(userAuthenticationService).authenticateTrainee(traineeUsername, password);
//        verify(trainingServiceWithoutPassword).findTraineeTrainings(traineeUsername, traineeFilter);
//
//        assertEquals(2, result.size());
//        assertSame(training1, result.get(0));
//        assertSame(training2, result.get(1));
//    }
//
//    @Test
//    void givenAuthenticationFails_whenFindTraineeTrainings_thenDoNotCallInnerService() {
//        String traineeUsername = "trainee.u";
//        String password = "bad";
//
//        doThrow(new RuntimeException("auth failed"))
//                .when(userAuthenticationService)
//                .authenticateTrainee(traineeUsername, password);
//
//        assertThrows(RuntimeException.class, () ->
//                service.findTraineeTrainings(traineeUsername, password, null)
//        );
//
//        verify(trainingServiceWithoutPassword, never())
//                .findTraineeTrainings(anyString(), any());
//    }
//
//    @Test
//    void givenValidCredentials_whenFindTrainerTrainings_thenAuthenticateAndDelegateToInnerService() {
//        String trainerUsername = "trainer.u";
//        String password = "pwd";
//
//        TrainerFilter trainerFilter = new TrainerFilter(
//                LocalDate.of(2024, 2, 1),
//                LocalDate.of(2024, 2, 28),
//                "John"
//        );
//
//        Training training1 = training(3L);
//        Training training2 = training(4L);
//
//        when(trainingServiceWithoutPassword.findTrainerTrainings(trainerUsername, trainerFilter))
//                .thenReturn(List.of(training1, training2));
//
//        List<Training> result = service.findTrainerTrainings(trainerUsername, password, trainerFilter);
//
//        verify(userAuthenticationService).authenticateTrainer(trainerUsername, password);
//        verify(trainingServiceWithoutPassword).findTrainerTrainings(trainerUsername, trainerFilter);
//
//        assertEquals(2, result.size());
//        assertSame(training1, result.get(0));
//        assertSame(training2, result.get(1));
//    }
//
//    @Test
//    void givenAuthenticationFails_whenFindTrainerTrainings_thenDoNotCallInnerService() {
//        String trainerUsername = "trainer.u";
//        String password = "bad";
//
//        doThrow(new RuntimeException("auth failed"))
//                .when(userAuthenticationService)
//                .authenticateTrainer(trainerUsername, password);
//
//        assertThrows(RuntimeException.class, () ->
//                service.findTrainerTrainings(trainerUsername, password, null)
//        );
//
//        verify(trainingServiceWithoutPassword, never())
//                .findTrainerTrainings(anyString(), any());
//    }
//}
