//package com.example.gymyou.controller;
//
//import com.example.gymyou.dto.auth.ChangePasswordRequest;
//import com.example.gymyou.service.users.Credentials;
//import com.example.gymyou.service.users.UserAuthenticationService;
//import com.example.gymyou.service.users.UserService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mock;
//import org.mockito.MockitoAnnotations;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.mockito.Mockito.*;
//
//class AuthControllerTest {
//
//    @Mock
//    private BasicAuthParser basicAuthParser;
//
//    @Mock
//    private UserAuthenticationService userAuthenticationService;
//
//    @Mock
//    private UserService userService;
//
//    private AuthController authController;
//
//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.openMocks(this);
//        authController = new AuthController(
//                basicAuthParser,
//                userAuthenticationService,
//                userService
//        );
//    }
//
//    private Credentials credentials() {
//        return new Credentials("user.u", "pwd");
//    }
//
//    private ChangePasswordRequest changePasswordRequest() {
//        ChangePasswordRequest request = new ChangePasswordRequest();
//        request.setUsername("user.u");
//        request.setNewPassword("NewPassword1");
//        return request;
//    }
//
//    @Test
//    void givenValidAuthorizationHeader_whenLogin_thenAuthenticateUserCalledAndOkReturned() {
//        String authHeader = "Basic someBase64";
//        Credentials credentials = credentials();
//        when(basicAuthParser.parse(authHeader)).thenReturn(credentials);
//
//        ResponseEntity<Void> response = authController.login(authHeader);
//
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        verify(basicAuthParser).parse(authHeader);
//        verify(userAuthenticationService).authenticateUser("user.u", "pwd");
//        verifyNoInteractions(userService);
//    }
//
//    @Test
//    void givenValidRequest_whenChangePassword_thenUserServiceCalledAndOkReturned() {
//        ChangePasswordRequest request = changePasswordRequest();
//
//        ResponseEntity<Void> response = authController.changePassword(request);
//
//        assertEquals(HttpStatus.OK, response.getStatusCode());
//        verify(userService).changePassword("user.u", "NewPassword1");
//        verifyNoInteractions(basicAuthParser, userAuthenticationService);
//    }
//}
