package com.example.gymyou.controller;

import com.example.gymyou.dto.auth.ChangePasswordRequest;
import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.service.users.BasicAuthParser;
import com.example.gymyou.service.users.Credentials;
import com.example.gymyou.service.users.UserAuthenticationService;
import com.example.gymyou.service.trainee.TraineeService;
import com.example.gymyou.service.trainer.TrainerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private BasicAuthParser basicAuthParser;

    @Mock
    private UserAuthenticationService userAuthenticationService;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainerService trainerService;

    private AuthController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new AuthController(
                basicAuthParser,
                userAuthenticationService,
                traineeService,
                trainerService
        );
    }

    private Credentials credentials(String username, String password) {
        return new Credentials(username, password);
    }

    private ChangePasswordRequest changePasswordRequest(String newPassword) {
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setNewPassword(newPassword);
        return request;
    }

    private TraineeEntity trainee() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setUsername("trainee.u");
        trainee.setPassword("pwd");
        trainee.setActive(true);
        return trainee;
    }

    private TrainerEntity trainer() {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setUsername("trainer.u");
        trainer.setPassword("pwd");
        trainer.setActive(true);
        return trainer;
    }

    private UserEntity genericUser() {
        UserEntity user = new UserEntity();
        user.setUsername("generic.u");
        user.setPassword("pwd");
        user.setActive(true);
        return user;
    }

    @Test
    void givenValidAuthorizationHeader_whenLogin_thenAuthenticateUserCalledAndOkReturned() {
        String authHeader = "Basic SomEtExT";
        Credentials credentials = credentials("user", "pass");
        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);

        ResponseEntity<Void> response = controller.login(authHeader);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(basicAuthParser).parse(authHeader);
        verify(userAuthenticationService).authenticateUser("user", "pass");
        verifyNoInteractions(traineeService, trainerService);
    }

    @Test
    void givenTraineeUser_whenChangePassword_thenTraineeServiceChangePasswordCalledAndOkReturned() {
        String authHeader = "Basic dHJhaW5lZS51OnB3ZA==";
        Credentials credentials = credentials("trainee.u", "pwd");
        ChangePasswordRequest request = changePasswordRequest("NewPassword1");

        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);
        when(userAuthenticationService.authenticate("trainee.u", "pwd"))
                .thenReturn(trainee());

        ResponseEntity<Void> response = controller.changePassword(authHeader, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(basicAuthParser).parse(authHeader);
        verify(userAuthenticationService).authenticate("trainee.u", "pwd");
        verify(traineeService).changePassword("trainee.u", "pwd", "NewPassword1");
        verifyNoInteractions(trainerService);
    }

    @Test
    void givenTrainerUser_whenChangePassword_thenTrainerServiceChangePasswordCalledAndOkReturned() {
        String authHeader = "Basic dHJhaW5lci51OnB3ZA==";
        Credentials credentials = credentials("trainer.u", "pwd");
        ChangePasswordRequest request = changePasswordRequest("NewPassword2");

        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);
        when(userAuthenticationService.authenticate("trainer.u", "pwd"))
                .thenReturn(trainer());

        ResponseEntity<Void> response = controller.changePassword(authHeader, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(basicAuthParser).parse(authHeader);
        verify(userAuthenticationService).authenticate("trainer.u", "pwd");
        verify(trainerService).changePassword("trainer.u", "pwd", "NewPassword2");
        verifyNoInteractions(traineeService);
    }

    @Test
    void givenNonTraineeAndNonTrainerUser_whenChangePassword_thenReturnsForbiddenAndDoesNotCallChangePassword() {
        String authHeader = "Basic Z2VuZXJpYy51OnB3ZA==";
        Credentials credentials = credentials("generic.u", "pwd");
        ChangePasswordRequest request = changePasswordRequest("NewPassword3");

        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);
        when(userAuthenticationService.authenticate("generic.u", "pwd"))
                .thenReturn(genericUser());

        ResponseEntity<Void> response = controller.changePassword(authHeader, request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(basicAuthParser).parse(authHeader);
        verify(userAuthenticationService).authenticate("generic.u", "pwd");
        verifyNoInteractions(traineeService, trainerService);
    }
}
