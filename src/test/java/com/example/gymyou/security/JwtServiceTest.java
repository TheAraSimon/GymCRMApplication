package com.example.gymyou.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtServiceTest {

    private JwtService jwtService;

    @Mock
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        jwtService = new JwtService();

        String rawSecret = "0123456789abcdef0123456789abcdef";
        String base64Secret = Base64.getEncoder().encodeToString(rawSecret.getBytes());

        ReflectionTestUtils.setField(jwtService, "secret", base64Secret);
        ReflectionTestUtils.setField(jwtService, "expirationMs", 60_000L);

        jwtService.init();
    }

    @Test
    void givenUsername_whenGenerateToken_thenTokenNotBlankAndContainsSubject() {
        String token = jwtService.generateToken("user.u");

        assertNotNull(token);
        assertFalse(token.isBlank());

        String username = jwtService.extractUsername(token);
        assertEquals("user.u", username);
    }

    @Test
    void givenGeneratedToken_whenExtractExpiration_thenNotNullAndInFuture() {
        String token = jwtService.generateToken("user.u");

        Instant exp = jwtService.extractExpiration(token);

        assertNotNull(exp);
        assertTrue(exp.isAfter(Instant.now()));
    }

    @Test
    void givenNullAuthorizationHeader_whenExtractToken_thenReturnsNull() {
        assertNull(jwtService.extractToken(null));
    }

    @Test
    void givenNonBearerAuthorizationHeader_whenExtractToken_thenReturnsNull() {
        assertNull(jwtService.extractToken("Basic abc"));
        assertNull(jwtService.extractToken("Token abc"));
        assertNull(jwtService.extractToken("Bear abc"));
    }

    @Test
    void givenBearerWithDifferentCaseAndSpaces_whenExtractToken_thenReturnsToken() {
        assertEquals("jwt", jwtService.extractToken("Bearer jwt"));
        assertEquals("jwt", jwtService.extractToken("bearer jwt"));
        assertEquals("jwt", jwtService.extractToken("  BEARER   jwt  "));
    }

    @Test
    void givenBearerButEmptyToken_whenExtractToken_thenReturnsNull() {
        assertNull(jwtService.extractToken("Bearer "));
        assertNull(jwtService.extractToken("Bearer     "));
        assertNull(jwtService.extractToken("   Bearer    "));
    }

    @Test
    void givenValidTokenAndMatchingUser_whenIsTokenValid_thenReturnsTrue() {
        String token = jwtService.generateToken("user.u");
        when(userDetails.getUsername()).thenReturn("user.u");

        boolean result = jwtService.isTokenValid(token, userDetails);

        assertTrue(result);
        verify(userDetails).getUsername();
    }

    @Test
    void givenValidTokenButDifferentUser_whenIsTokenValid_thenReturnsFalse() {
        String token = jwtService.generateToken("user.u");
        when(userDetails.getUsername()).thenReturn("other.u");

        boolean result = jwtService.isTokenValid(token, userDetails);

        assertFalse(result);
        verify(userDetails).getUsername();
    }

    @Test
    void givenNullToken_whenIsTokenValid_thenReturnsFalse() {
        when(userDetails.getUsername()).thenReturn("user.u");
        assertFalse(jwtService.isTokenValid(null, userDetails));
        verifyNoInteractions(userDetails);
    }

    @Test
    void givenBlankToken_whenIsTokenValid_thenReturnsFalse() {
        when(userDetails.getUsername()).thenReturn("user.u");
        assertFalse(jwtService.isTokenValid("   ", userDetails));
        verifyNoInteractions(userDetails);
    }

    @Test
    void givenNullUserDetails_whenIsTokenValid_thenReturnsFalse() {
        String token = jwtService.generateToken("user.u");
        assertFalse(jwtService.isTokenValid(token, null));
    }

    @Test
    void givenGarbageToken_whenIsTokenValid_thenReturnsFalse() {
        when(userDetails.getUsername()).thenReturn("user.u");

        boolean result = jwtService.isTokenValid("not-a-jwt", userDetails);

        assertFalse(result);
        verifyNoInteractions(userDetails);
    }

    @Test
    void givenNullToken_whenIsExpired_thenReturnsTrue() {
        assertTrue(jwtService.isExpired(null));
    }

    @Test
    void givenBlankToken_whenIsExpired_thenReturnsTrue() {
        assertTrue(jwtService.isExpired("   "));
    }

    @Test
    void givenFreshToken_whenIsExpired_thenReturnsFalse() {
        String token = jwtService.generateToken("user.u");

        boolean expired = jwtService.isExpired(token);

        assertFalse(expired);
    }

    @Test
    void givenExpiredToken_whenIsExpired_thenThrowsExpiredJwtException() {
        JwtService shortLivedJwtService = new JwtService();

        String rawSecret = "0123456789abcdef0123456789abcdef";
        String base64Secret = Base64.getEncoder().encodeToString(rawSecret.getBytes());

        ReflectionTestUtils.setField(shortLivedJwtService, "secret", base64Secret);
        ReflectionTestUtils.setField(shortLivedJwtService, "expirationMs", 1L);

        shortLivedJwtService.init();

        String token = shortLivedJwtService.generateToken("user.u");

        try {
            Thread.sleep(25);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Test interrupted");
        }

        assertThrows(io.jsonwebtoken.ExpiredJwtException.class, () -> shortLivedJwtService.isExpired(token));
    }


    @Test
    void givenJwtServiceWithNullSecret_whenInit_thenThrows() {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secret", null);
        ReflectionTestUtils.setField(service, "expirationMs", 1L);

        IllegalStateException ex = assertThrows(IllegalStateException.class, service::init);
        assertEquals("app.jwt.secret is not set", ex.getMessage());
    }

    @Test
    void givenJwtServiceWithTooShortSecret_whenInit_thenThrows() {
        JwtService service = new JwtService();
        String base64Short = Base64.getEncoder().encodeToString("short".getBytes());

        ReflectionTestUtils.setField(service, "secret", base64Short);
        ReflectionTestUtils.setField(service, "expirationMs", 1L);

        IllegalStateException ex = assertThrows(IllegalStateException.class, service::init);
        assertEquals("app.jwt.secret is too short for HS256. Use 32+ bytes (prefer Base64).", ex.getMessage());
    }


    @Test
    void givenTokenSignedWithDifferentKey_whenExtractUsername_thenThrowsJwtException() {
        JwtService serviceA = new JwtService();
        String rawSecretA = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        String base64SecretA = Base64.getEncoder().encodeToString(rawSecretA.getBytes());
        ReflectionTestUtils.setField(serviceA, "secret", base64SecretA);
        ReflectionTestUtils.setField(serviceA, "expirationMs", 60_000L);
        serviceA.init();
        String token = serviceA.generateToken("user.u");

        JwtService serviceB = new JwtService();
        String rawSecretB = "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb";
        String base64SecretB = Base64.getEncoder().encodeToString(rawSecretB.getBytes());
        ReflectionTestUtils.setField(serviceB, "secret", base64SecretB);
        ReflectionTestUtils.setField(serviceB, "expirationMs", 60_000L);
        serviceB.init();

        assertThrows(JwtException.class, () -> serviceB.extractUsername(token));
    }
}
