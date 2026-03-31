package com.example.gymyou.unit.controller;

import com.example.gymyou.controller.AuthController;
import com.example.gymyou.dto.auth.ChangePasswordRequest;
import com.example.gymyou.dto.auth.LoginRequest;
import com.example.gymyou.service.users.UserAuthenticationService;
import com.example.gymyou.service.users.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private UserAuthenticationService userAuthenticationService;
    @Mock
    private UserService userService;

    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authController = new AuthController(userAuthenticationService, userService);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private LoginRequest loginRequest() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("user.u");
        loginRequest.setPassword("pwd");
        return loginRequest;
    }

    private ChangePasswordRequest changePasswordRequest() {
        ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest();
        changePasswordRequest.setUsername("user.u");
        changePasswordRequest.setOldPassword("OldPassword1");
        changePasswordRequest.setNewPassword("NewPassword1");
        return changePasswordRequest;
    }

    @Test
    void givenValidLoginRequest_whenLogin_thenLoginCalledAndAuthorizationHeaderReturned() {
        LoginRequest loginRequest = loginRequest();
        when(userAuthenticationService.login("user.u", "pwd")).thenReturn("jwt-token");

        ResponseEntity<Void> response = authController.login(loginRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody(), "Response body must be null");

        String authHeader = response.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        assertEquals("Bearer jwt-token", authHeader);

        verify(userAuthenticationService).login("user.u", "pwd");
        verifyNoInteractions(userService);
    }

    @Test
    void givenValidRequest_whenChangePassword_thenUserServiceCalledAndOkReturned() {
        ChangePasswordRequest changePasswordRequest = changePasswordRequest();

        ResponseEntity<Void> response = authController.changePassword(changePasswordRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService).changePassword("user.u", "OldPassword1", "NewPassword1");
        verifyNoInteractions(userAuthenticationService);
    }
}
