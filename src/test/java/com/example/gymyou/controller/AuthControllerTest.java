package com.example.gymyou.controller;

import com.example.gymyou.dto.auth.ChangePasswordRequest;
import com.example.gymyou.dto.auth.LoginRequest;
import com.example.gymyou.dto.auth.LoginResponse;
import com.example.gymyou.service.users.UserAuthenticationService;
import com.example.gymyou.service.users.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private UserAuthenticationService userAuthenticationService;

    @Mock
    private UserService userService;

    @Mock
    private HttpServletRequest httpServletRequest;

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
    void givenValidLoginRequest_whenLogin_thenLoginCalledAndTokenReturned() {
        LoginRequest loginRequest = loginRequest();
        when(userAuthenticationService.login("user.u", "pwd")).thenReturn("jwt-token");

        ResponseEntity<LoginResponse> response = authController.login(loginRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        LoginResponse loginResponse = response.getBody();
        assertNotNull(loginResponse, "Response body must not be null");

        assertEquals("jwt-token", loginResponse.getAccessToken());

        verify(userAuthenticationService).login("user.u", "pwd");
        verifyNoInteractions(userService);
    }

    @Test
    void givenAuthenticatedUserAndAuthorizationHeader_whenLogout_thenLogoutCalledAndOkReturned() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user.u", null)
        );
        when(httpServletRequest.getHeader("Authorization")).thenReturn("Bearer jwt-token");

        ResponseEntity<Void> response = authController.logout(httpServletRequest);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(httpServletRequest).getHeader("Authorization");
        verify(userAuthenticationService).logout("Bearer jwt-token");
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
