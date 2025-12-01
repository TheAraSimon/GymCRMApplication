//package com.example.gymyou.service.trainee;
//
//import com.example.gymyou.exception.AuthenticationException;
//import com.example.gymyou.model.Trainee;
//import com.example.gymyou.model.Trainer;
//import com.example.gymyou.service.auth.UserAuthenticationService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InOrder;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//
//import java.time.LocalDate;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertSame;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.Mockito.*;
//
//class TraineeServiceImplTest {
//    @Mock
//    private TraineeServiceWithoutPassword traineeServiceWithoutPassword;
//
//    @Mock
//    private UserAuthenticationService userAuthenticationService;
//
//    private TraineeServiceImpl service;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        service = new TraineeServiceImpl(traineeServiceWithoutPassword, userAuthenticationService);
//    }
//
//    @Test
//    void givenValidInput_whenCreate_thenDelegatesToInnerService() {
//        String firstName = "John";
//        String lastName = "Doe";
//        LocalDate dateOfBirth = LocalDate.of(1990, 1, 1);
//        String address = "Address";
//
//        Trainee trainee = new Trainee();
//        when(traineeServiceWithoutPassword.create(firstName, lastName, dateOfBirth, address))
//                .thenReturn(trainee);
//
//        Trainee result = service.create(firstName, lastName, dateOfBirth, address);
//
//        verifyNoInteractions(userAuthenticationService);
//        verify(traineeServiceWithoutPassword).create(firstName, lastName, dateOfBirth, address);
//        assertSame(trainee, result);
//    }
//
//    @Test
//    void givenValidCredentials_whenSelectByUsername_thenAuthenticatesAndDelegates() {
//        String username = "John.Doe";
//        String password = "pwd";
//
//        Trainee trainee = new Trainee();
//        when(traineeServiceWithoutPassword.getTraineeByUsername(username)).thenReturn(trainee);
//
//        Trainee result = service.getTraineeByUsername(username, password);
//
//        InOrder inOrder = inOrder(userAuthenticationService, traineeServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainee(username, password);
//        inOrder.verify(traineeServiceWithoutPassword).getTraineeByUsername(username);
//
//        assertSame(trainee, result);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenSelectByUsername_thenThrowsAndDoesNotDelegate() {
//        String username = "John.Doe";
//        String password = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainee(username, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.getTraineeByUsername(username, password));
//
//        verifyNoInteractions(traineeServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenUpdate_thenAuthenticatesAndDelegates() {
//        String username = "John.Doe";
//        String password = "pwd";
//        LocalDate dateOfBirth = LocalDate.of(2000, 1, 1);
//        String address = "New";
//        Boolean isActive = Boolean.TRUE;
//
//        Trainee trainee = new Trainee();
//        when(traineeServiceWithoutPassword.update(username, dateOfBirth, address, isActive))
//                .thenReturn(trainee);
//
//        Trainee result = service.update(username, password, dateOfBirth, address, isActive);
//
//        InOrder inOrder = inOrder(userAuthenticationService, traineeServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainee(username, password);
//        inOrder.verify(traineeServiceWithoutPassword).update(username, dateOfBirth, address, isActive);
//
//        assertSame(trainee, result);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenUpdate_thenThrowsAndDoesNotDelegate() {
//        String username = "John.Doe";
//        String password = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainee(username, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.update(username, password, LocalDate.now(), "Addr", true));
//
//        verifyNoInteractions(traineeServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenChangePassword_thenAuthenticatesAndDelegates() {
//        String username = "John.Doe";
//        String oldPassword = "old";
//
//        service.changePassword(username, oldPassword);
//
//        InOrder inOrder = inOrder(userAuthenticationService, traineeServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainee(username, oldPassword);
//        inOrder.verify(traineeServiceWithoutPassword).changePassword(username);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenChangePassword_thenThrowsAndDoesNotDelegate() {
//        String username = "John.Doe";
//        String oldPassword = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainee(username, oldPassword);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.changePassword(username, oldPassword));
//
//        verifyNoInteractions(traineeServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenActivate_thenAuthenticatesAndDelegates() {
//        String username = "John.Doe";
//        String password = "pwd";
//
//        service.activate(username, password);
//
//        InOrder inOrder = inOrder(userAuthenticationService, traineeServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainee(username, password);
//        inOrder.verify(traineeServiceWithoutPassword).activate(username);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenActivate_thenThrowsAndDoesNotDelegate() {
//        String username = "John.Doe";
//        String password = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainee(username, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.activate(username, password));
//
//        verifyNoInteractions(traineeServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenDeactivate_thenAuthenticatesAndDelegates() {
//        String username = "John.Doe";
//        String password = "pwd";
//
//        service.deactivate(username, password);
//
//        InOrder inOrder = inOrder(userAuthenticationService, traineeServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainee(username, password);
//        inOrder.verify(traineeServiceWithoutPassword).deactivate(username);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenDeactivate_thenThrowsAndDoesNotDelegate() {
//        String username = "John.Doe";
//        String password = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainee(username, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.deactivate(username, password));
//
//        verifyNoInteractions(traineeServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenDeleteByUsername_thenAuthenticatesAndDelegates() {
//        String username = "John.Doe";
//        String password = "pwd";
//
//        service.deleteByUsername(username, password);
//
//        InOrder inOrder = inOrder(userAuthenticationService, traineeServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainee(username, password);
//        inOrder.verify(traineeServiceWithoutPassword).deleteByUsername(username);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenDeleteByUsername_thenThrowsAndDoesNotDelegate() {
//        String username = "John.Doe";
//        String password = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainee(username, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.deleteByUsername(username, password));
//
//        verifyNoInteractions(traineeServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenUpdateTrainers_thenAuthenticatesAndDelegates() {
//        String traineeUsername = "trainee.u";
//        String password = "pwd";
//        List<String> trainerUsernames = List.of("t1", "t2");
//
//        service.updateTrainersOfTrainee(traineeUsername, password, trainerUsernames);
//
//        InOrder inOrder = inOrder(userAuthenticationService, traineeServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainee(traineeUsername, password);
//        inOrder.verify(traineeServiceWithoutPassword)
//                .updateTrainersOfTrainee(traineeUsername, trainerUsernames);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenUpdateTrainers_thenThrowsAndDoesNotDelegate() {
//        String traineeUsername = "trainee.u";
//        String password = "bad";
//        List<String> trainerUsernames = List.of("t1", "t2");
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainee(traineeUsername, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.updateTrainersOfTrainee(traineeUsername, password, trainerUsernames));
//
//        verifyNoInteractions(traineeServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenFindNotAssignedTrainers_thenAuthenticatesAndDelegates() {
//        String traineeUsername = "trainee.u";
//        String password = "pwd";
//
//        Trainer trainer1 = new Trainer();
//        Trainer trainer2 = new Trainer();
//        when(traineeServiceWithoutPassword.findNotAssignedTrainersToTrainee(traineeUsername))
//                .thenReturn(List.of(trainer1, trainer2));
//
//        List<Trainer> result = service.findNotAssignedTrainersToTrainee(traineeUsername, password);
//
//        InOrder inOrder = inOrder(userAuthenticationService, traineeServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainee(traineeUsername, password);
//        inOrder.verify(traineeServiceWithoutPassword)
//                .findNotAssignedTrainersToTrainee(traineeUsername);
//
//        assertSame(trainer1, result.get(0));
//        assertSame(trainer2, result.get(1));
//    }
//
//    @Test
//    void givenInvalidCredentials_whenFindNotAssignedTrainers_thenThrowsAndDoesNotDelegate() {
//        String traineeUsername = "trainee.u";
//        String password = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainee(traineeUsername, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.findNotAssignedTrainersToTrainee(traineeUsername, password));
//
//        verifyNoInteractions(traineeServiceWithoutPassword);
//    }
//}
