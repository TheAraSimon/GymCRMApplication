package com.example.gymyou.client.trainerworkloadservice;

import com.example.gymyou.security.JwtService;
import com.example.gymyou.security.TokenBlacklistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InternalAuthControllerTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private TokenBlacklistService tokenBlacklistService;

    private InternalAuthController controller;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        controller = new InternalAuthController(jwtService, tokenBlacklistService);
    }

    @Test
    void givenValidToken_whenValidateToken_thenReturnsNoContent() {
        String authHeader = "Bearer good.jwt";
        String token = "good.jwt";

        when(jwtService.extractToken(authHeader)).thenReturn(token);
        when(tokenBlacklistService.isRevoked(token)).thenReturn(false);
        when(jwtService.isTokenValid(token)).thenReturn(true);

        ResponseEntity<Void> response = controller.validateToken(authHeader, "tx-1");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(jwtService).extractToken(authHeader);
        verify(tokenBlacklistService).isRevoked(token);
        verify(jwtService).isTokenValid(token);
        verifyNoMoreInteractions(jwtService, tokenBlacklistService);
    }

    @Test
    void givenNullAuthorizationHeader_whenValidateToken_thenReturnsUnauthorized() {
        when(jwtService.extractToken(null)).thenReturn(null);

        ResponseEntity<Void> response = controller.validateToken(null, "tx-1");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        verify(jwtService).extractToken(null);
        verifyNoInteractions(tokenBlacklistService);
        verify(jwtService, never()).isTokenValid(anyString());
        verifyNoMoreInteractions(jwtService);
    }

    @Test
    void givenExtractedTokenIsBlank_whenValidateToken_thenReturnsUnauthorized() {
        String authHeader = "Bearer   ";
        when(jwtService.extractToken(authHeader)).thenReturn("   ");

        ResponseEntity<Void> response = controller.validateToken(authHeader, "tx-1");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        verify(jwtService).extractToken(authHeader);
        verifyNoInteractions(tokenBlacklistService);
        verify(jwtService, never()).isTokenValid(anyString());
        verifyNoMoreInteractions(jwtService);
    }

    @Test
    void givenRevokedToken_whenValidateToken_thenReturnsUnauthorized() {
        String authHeader = "Bearer revoked.jwt";
        String token = "revoked.jwt";

        when(jwtService.extractToken(authHeader)).thenReturn(token);
        when(tokenBlacklistService.isRevoked(token)).thenReturn(true);

        ResponseEntity<Void> response = controller.validateToken(authHeader, "tx-1");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        verify(jwtService).extractToken(authHeader);
        verify(tokenBlacklistService).isRevoked(token);
        verify(jwtService, never()).isTokenValid(anyString());
        verifyNoMoreInteractions(jwtService, tokenBlacklistService);
    }

    @Test
    void givenNotRevokedButInvalidJwt_whenValidateToken_thenReturnsUnauthorized() {
        String authHeader = "Bearer bad.jwt";
        String token = "bad.jwt";

        when(jwtService.extractToken(authHeader)).thenReturn(token);
        when(tokenBlacklistService.isRevoked(token)).thenReturn(false);
        when(jwtService.isTokenValid(token)).thenReturn(false);

        ResponseEntity<Void> response = controller.validateToken(authHeader, "tx-1");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        verify(jwtService).extractToken(authHeader);
        verify(tokenBlacklistService).isRevoked(token);
        verify(jwtService).isTokenValid(token);
        verifyNoMoreInteractions(jwtService, tokenBlacklistService);
    }

    @Test
    void givenJwtServiceThrows_whenValidateToken_thenReturnsUnauthorized() {
        String authHeader = "Bearer whatever";
        when(jwtService.extractToken(authHeader)).thenThrow(new RuntimeException("boom"));

        ResponseEntity<Void> response = controller.validateToken(authHeader, "tx-1");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        verify(jwtService).extractToken(authHeader);
        verifyNoInteractions(tokenBlacklistService);
        verify(jwtService, never()).isTokenValid(anyString());
        verifyNoMoreInteractions(jwtService);
    }

    @Test
    void givenBlacklistServiceThrows_whenValidateToken_thenReturnsUnauthorized() {
        String authHeader = "Bearer good.jwt";
        String token = "good.jwt";

        when(jwtService.extractToken(authHeader)).thenReturn(token);
        when(tokenBlacklistService.isRevoked(token)).thenThrow(new RuntimeException("db down"));

        ResponseEntity<Void> response = controller.validateToken(authHeader, "tx-1");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        verify(jwtService).extractToken(authHeader);
        verify(tokenBlacklistService).isRevoked(token);
        verify(jwtService, never()).isTokenValid(anyString());
        verifyNoMoreInteractions(jwtService, tokenBlacklistService);
    }

    @Test
    void givenIsTokenValidThrows_whenValidateToken_thenReturnsUnauthorized() {
        String authHeader = "Bearer good.jwt";
        String token = "good.jwt";

        when(jwtService.extractToken(authHeader)).thenReturn(token);
        when(tokenBlacklistService.isRevoked(token)).thenReturn(false);
        when(jwtService.isTokenValid(token)).thenThrow(new RuntimeException("parse failed"));

        ResponseEntity<Void> response = controller.validateToken(authHeader, "tx-1");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        verify(jwtService).extractToken(authHeader);
        verify(tokenBlacklistService).isRevoked(token);
        verify(jwtService).isTokenValid(token);
        verifyNoMoreInteractions(jwtService, tokenBlacklistService);
    }
}
