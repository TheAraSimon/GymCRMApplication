package com.example.gymyou.unit.security;

import com.example.gymyou.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;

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

        String rawSecret = "0123456789abcdef0123456789abcdef";
        String base64Secret = Base64.getEncoder().encodeToString(rawSecret.getBytes());

        jwtService = new JwtService(base64Secret, 60_000L);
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
        Instant before = Instant.now();
        String token = jwtService.generateToken("user.u");

        Instant exp = jwtService.extractExpiration(token);
        Instant after = Instant.now();

        assertNotNull(exp);
        assertTrue(exp.isAfter(after));
        assertTrue(exp.isBefore(before.plusSeconds(70)));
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
    void givenBearerWithoutSpaceAfterWord_whenExtractToken_thenReturnsNull() {
        assertNull(jwtService.extractToken("Bearerjwt"));
        assertNull(jwtService.extractToken("BEARERjwt"));
    }

    @Test
    void givenValidToken_whenIsTokenValidWithoutUserDetails_thenReturnsTrue() {
        String token = jwtService.generateToken("user.u");
        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void givenNullToken_whenIsTokenValidWithoutUserDetails_thenReturnsFalse() {
        assertFalse(jwtService.isTokenValid(null));
    }

    @Test
    void givenBlankToken_whenIsTokenValidWithoutUserDetails_thenReturnsFalse() {
        assertFalse(jwtService.isTokenValid("   "));
    }

    @Test
    void givenGarbageToken_whenIsTokenValidWithoutUserDetails_thenReturnsFalse() {
        assertFalse(jwtService.isTokenValid("not-a-jwt"));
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
    void givenNullToken_whenIsTokenValidWithUserDetails_thenReturnsFalse() {
        assertFalse(jwtService.isTokenValid(null, userDetails));
        verifyNoInteractions(userDetails);
    }

    @Test
    void givenBlankToken_whenIsTokenValidWithUserDetails_thenReturnsFalse() {
        assertFalse(jwtService.isTokenValid("   ", userDetails));
        verifyNoInteractions(userDetails);
    }

    @Test
    void givenNullUserDetails_whenIsTokenValid_thenReturnsFalse() {
        String token = jwtService.generateToken("user.u");
        assertFalse(jwtService.isTokenValid(token, null));
    }

    @Test
    void givenGarbageToken_whenIsTokenValidWithUserDetails_thenReturnsFalse() {
        assertFalse(jwtService.isTokenValid("not-a-jwt", userDetails));
        verifyNoInteractions(userDetails);
    }

    @Test
    void givenExpiredToken_whenIsTokenValid_thenReturnsFalse() {
        String rawSecret = "0123456789abcdef0123456789abcdef";
        String base64Secret = Base64.getEncoder().encodeToString(rawSecret.getBytes());

        JwtService shortLivedService = new JwtService(base64Secret, -1L);
        String token = shortLivedService.generateToken("user.u");

        assertFalse(shortLivedService.isTokenValid(token));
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
        assertFalse(jwtService.isExpired(token));
    }

    @Test
    void givenExpiredToken_whenIsExpired_thenThrowsExpiredJwtException() {
        String rawSecret = "0123456789abcdef0123456789abcdef";
        String base64Secret = Base64.getEncoder().encodeToString(rawSecret.getBytes());

        JwtService jwtService = new JwtService(base64Secret, 1L);

        String token = jwtService.generateToken("user.u");

        try {
            Thread.sleep(25);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Test interrupted");
        }

        assertThrows(io.jsonwebtoken.ExpiredJwtException.class, () -> jwtService.isExpired(token));
    }


    @Test
    void givenNullSecret_whenCreateJwtService_thenThrows() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> new JwtService(null, 60_000L)
        );
        assertEquals("app.jwt.secret is not set", ex.getMessage());
    }

    @Test
    void givenTooShortSecret_whenCreateJwtService_thenThrows() {
        String base64Short = Base64.getEncoder().encodeToString("short".getBytes());

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> new JwtService(base64Short, 60_000L)
        );
        assertEquals(
                "app.jwt.secret is too short for HS256. Use 32+ bytes (prefer Base64).",
                ex.getMessage()
        );
    }

    @Test
    void givenTokenSignedWithDifferentKey_whenExtractUsername_thenThrowsJwtException() {
        String base64SecretA = Base64.getEncoder()
                .encodeToString("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa".getBytes());
        JwtService serviceA = new JwtService(base64SecretA, 60_000L);

        String token = serviceA.generateToken("user.u");

        String base64SecretB = Base64.getEncoder()
                .encodeToString("bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb".getBytes());
        JwtService serviceB = new JwtService(base64SecretB, 60_000L);

        assertThrows(JwtException.class, () -> serviceB.extractUsername(token));
    }
}
