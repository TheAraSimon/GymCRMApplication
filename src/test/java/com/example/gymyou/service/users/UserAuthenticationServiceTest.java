package com.example.gymyou.service.users;

import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.security.BruteForceProtector;
import com.example.gymyou.security.JwtService;
import com.example.gymyou.security.TokenBlacklistService;
import io.micrometer.core.instrument.Counter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserAuthenticationServiceTest {

    @Mock
    private Counter loginFailureCounter;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private BruteForceProtector bruteForceProtector;

    @Mock
    private JwtService jwtService;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    private UserAuthenticationService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new UserAuthenticationService(
                loginFailureCounter,
                authenticationManager,
                bruteForceProtector,
                jwtService,
                tokenBlacklistService
        );
    }

    @Test
    void givenLockedUser_whenLogin_thenThrowsLocked() {
        when(bruteForceProtector.isLocked("user")).thenReturn(true);
        when(bruteForceProtector.lockedUntil("user")).thenReturn(Instant.parse("2025-12-18T00:00:00Z"));

        AuthenticationException authenticationException = assertThrows(
                AuthenticationException.class,
                () -> service.login("user", "pwd")
        );

        assertEquals("User is locked. Try again later.", authenticationException.getMessage());
        verify(bruteForceProtector).isLocked("user");
        verify(bruteForceProtector).lockedUntil("user");

        verifyNoInteractions(authenticationManager, jwtService, loginFailureCounter, tokenBlacklistService);
        verify(bruteForceProtector, never()).onSuccess(anyString());
        verify(bruteForceProtector, never()).onFailure(anyString());
    }

    @Test
    void givenValidCredentials_whenLogin_thenAuthenticatesResetsBruteForceAndReturnsJwt() {
        when(bruteForceProtector.isLocked("user")).thenReturn(false);
        when(jwtService.generateToken("user")).thenReturn("jwt-token");

        String token = service.login("user", "pwd");

        assertEquals("jwt-token", token);

        ArgumentCaptor<UsernamePasswordAuthenticationToken> captor =
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authenticationManager).authenticate(captor.capture());

        UsernamePasswordAuthenticationToken authToken = captor.getValue();
        assertEquals("user", authToken.getPrincipal());
        assertEquals("pwd", authToken.getCredentials());

        verify(bruteForceProtector).onSuccess("user");
        verify(jwtService).generateToken("user");

        verify(bruteForceProtector, never()).onFailure(anyString());
        verify(loginFailureCounter, never()).increment();
        verifyNoInteractions(tokenBlacklistService);
    }

    @Test
    void givenBadCredentials_whenLogin_andNotLockedAfterFailure_thenIncrementsCounterCallsOnFailureAndThrowsBadCredentials() {
        when(bruteForceProtector.isLocked("user")).thenReturn(false);
        doThrow(new BadCredentialsException("bad"))
                .when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        when(bruteForceProtector.isLocked("user")).thenReturn(false);

        AuthenticationException authenticationException = assertThrows(
                AuthenticationException.class,
                () -> service.login("user", "wrong")
        );

        assertEquals("Bad credentials", authenticationException.getMessage());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(loginFailureCounter).increment();
        verify(bruteForceProtector).onFailure("user");
        verify(bruteForceProtector, atLeastOnce()).isLocked("user");

        verify(bruteForceProtector, never()).onSuccess(anyString());
        verify(jwtService, never()).generateToken(anyString());
        verifyNoInteractions(tokenBlacklistService);
    }

    @Test
    void givenBadCredentials_whenLogin_andLockedAfterFailure_thenThrowsLocked() {
        when(bruteForceProtector.isLocked("user")).thenReturn(false, true);

        doThrow(new BadCredentialsException("bad"))
                .when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        when(bruteForceProtector.lockedUntil("user"))
                .thenReturn(Instant.parse("2025-12-18T00:05:00Z"));

        AuthenticationException ex = assertThrows(
                AuthenticationException.class,
                () -> service.login("user", "wrong")
        );

        assertEquals("User is locked. Try again later.", ex.getMessage());

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(loginFailureCounter).increment();
        verify(bruteForceProtector).onFailure("user");
        verify(bruteForceProtector, times(2)).isLocked("user");
        verify(bruteForceProtector).lockedUntil("user");

        verify(bruteForceProtector, never()).onSuccess(anyString());
        verify(jwtService, never()).generateToken(anyString());
        verifyNoInteractions(tokenBlacklistService);
    }


    @Test
    void givenNullOrNonBearerHeader_whenLogout_thenDoesNothing() {
        when(jwtService.extractToken(null)).thenReturn(null);

        service.logout(null);

        verify(jwtService).extractToken(null);
        verifyNoInteractions(tokenBlacklistService);
        verify(jwtService, never()).extractExpiration(anyString());
    }

    @Test
    void givenBearerHeader_whenLogout_thenRevokesTokenWithExpiration() {
        when(jwtService.extractToken("Bearer abc")).thenReturn("abc");
        Instant exp = Instant.parse("2025-12-18T01:00:00Z");
        when(jwtService.extractExpiration("abc")).thenReturn(exp);

        service.logout("Bearer abc");

        verify(jwtService).extractToken("Bearer abc");
        verify(jwtService).extractExpiration("abc");
        verify(tokenBlacklistService).revoke("abc", exp);
    }
}
