//package com.example.gymyou.service.trainer;
//
//import com.example.gymyou.exception.AuthenticationException;
//import com.example.gymyou.model.Trainer;
//import com.example.gymyou.model.TrainingTypeName;
//import com.example.gymyou.service.auth.UserAuthenticationService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.InOrder;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//
//import static org.junit.jupiter.api.Assertions.assertSame;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.Mockito.*;
//
//class TrainerServiceImplTest {
//
//    @Mock
//    private TrainerServiceWithoutPassword trainerServiceWithoutPassword;
//    @Mock
//    private UserAuthenticationService userAuthenticationService;
//
//    private TrainerServiceImpl service;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        service = new TrainerServiceImpl(trainerServiceWithoutPassword, userAuthenticationService);
//    }
//
//    @Test
//    void givenValidInput_whenCreate_thenDelegatesToInnerService() {
//        String firstName = "Alex";
//        String lastName = "Ronaldo";
//        TrainingTypeName specialization = TrainingTypeName.FITNESS;
//
//        Trainer trainer = new Trainer();
//        when(trainerServiceWithoutPassword.create(firstName, lastName, specialization))
//                .thenReturn(trainer);
//
//        Trainer result = service.create(firstName, lastName, specialization);
//
//        verifyNoInteractions(userAuthenticationService);
//        verify(trainerServiceWithoutPassword).create(firstName, lastName, specialization);
//        assertSame(trainer, result);
//    }
//
//    @Test
//    void givenValidCredentials_whenSelectByUsername_thenAuthenticatesAndDelegates() {
//        String username = "Alex.Ronaldo";
//        String password = "pwd";
//
//        Trainer trainer = new Trainer();
//        when(trainerServiceWithoutPassword.getTrainerByUsername(username))
//                .thenReturn(trainer);
//
//        Trainer result = service.getTrainerByUsername(username, password);
//
//        InOrder inOrder = inOrder(userAuthenticationService, trainerServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainer(username, password);
//        inOrder.verify(trainerServiceWithoutPassword).getTrainerByUsername(username);
//
//        assertSame(trainer, result);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenSelectByUsername_thenThrowsAndDoesNotDelegate() {
//        String username = "Alex.Ronaldo";
//        String password = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainer(username, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.getTrainerByUsername(username, password));
//
//        verifyNoInteractions(trainerServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenUpdate_thenAuthenticatesAndDelegates() {
//        String username = "Alex.Ronaldo";
//        String password = "pwd";
//        TrainingTypeName specialization = TrainingTypeName.FITNESS;
//        Boolean isActive = Boolean.TRUE;
//
//        Trainer trainer = new Trainer();
//        when(trainerServiceWithoutPassword.update(username, specialization, isActive))
//                .thenReturn(trainer);
//
//        Trainer result = service.update(username, password, specialization, isActive);
//
//        InOrder inOrder = inOrder(userAuthenticationService, trainerServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainer(username, password);
//        inOrder.verify(trainerServiceWithoutPassword).update(username, specialization, isActive);
//
//        assertSame(trainer, result);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenUpdate_thenThrowsAndDoesNotDelegate() {
//        String username = "Alex.Ronaldo";
//        String password = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainer(username, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.update(username, password, TrainingTypeName.FITNESS, true));
//
//        verifyNoInteractions(trainerServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenChangePassword_thenAuthenticatesAndDelegates() {
//        String username = "Alex.Ronaldo";
//        String oldPassword = "old";
//
//        service.changePassword(username, oldPassword);
//
//        InOrder inOrder = inOrder(userAuthenticationService, trainerServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainer(username, oldPassword);
//        inOrder.verify(trainerServiceWithoutPassword).changePassword(username);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenChangePassword_thenThrowsAndDoesNotDelegate() {
//        String username = "Alex.Ronaldo";
//        String oldPassword = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainer(username, oldPassword);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.changePassword(username, oldPassword));
//
//        verifyNoInteractions(trainerServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenActivate_thenAuthenticatesAndDelegates() {
//        String username = "Alex.Ronaldo";
//        String password = "pwd";
//
//        service.activate(username, password);
//
//        InOrder inOrder = inOrder(userAuthenticationService, trainerServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainer(username, password);
//        inOrder.verify(trainerServiceWithoutPassword).activate(username);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenActivate_thenThrowsAndDoesNotDelegate() {
//        String username = "Alex.Ronaldo";
//        String password = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainer(username, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.activate(username, password));
//
//        verifyNoInteractions(trainerServiceWithoutPassword);
//    }
//
//    @Test
//    void givenValidCredentials_whenDeactivate_thenAuthenticatesAndDelegates() {
//        String username = "Alex.Ronaldo";
//        String password = "pwd";
//
//        service.deactivate(username, password);
//
//        InOrder inOrder = inOrder(userAuthenticationService, trainerServiceWithoutPassword);
//        inOrder.verify(userAuthenticationService).authenticateTrainer(username, password);
//        inOrder.verify(trainerServiceWithoutPassword).deactivate(username);
//    }
//
//    @Test
//    void givenInvalidCredentials_whenDeactivate_thenThrowsAndDoesNotDelegate() {
//        String username = "Alex.Ronaldo";
//        String password = "bad";
//
//        doThrow(new AuthenticationException("Bad credentials"))
//                .when(userAuthenticationService).authenticateTrainer(username, password);
//
//        assertThrows(AuthenticationException.class,
//                () -> service.deactivate(username, password));
//
//        verifyNoInteractions(trainerServiceWithoutPassword);
//    }
//}
