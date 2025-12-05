package com.example.gymyou.service.users;

import com.example.gymyou.exception.AuthenticationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class BasicAuthParserTest {

    private BasicAuthParser parser;

    @BeforeEach
    void setUp() {
        parser = new BasicAuthParser();
    }

    private String basicHeader() {
        String raw = "Ara.Simon" + ":" + "Password1";
        String base64 = Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        return "Basic " + base64;
    }

    @Test
    void givenValidBasicHeader_whenParse_thenReturnsCredentials() {
        String header = basicHeader();

        Credentials result = parser.parse(header);

        assertEquals("Ara.Simon", result.username());
        assertEquals("Password1", result.password());
    }

    @Test
    void givenNullHeader_whenParse_thenThrowsAuthenticationException() {
        AuthenticationException e = assertThrows(
                AuthenticationException.class,
                () -> parser.parse(null)
        );

        assertEquals("Missing or invalid Authorization header", e.getMessage());
    }

    @Test
    void givenNonBasicHeader_whenParse_thenThrowsAuthenticationException() {
        String header = "Bearer something";

        AuthenticationException e = assertThrows(
                AuthenticationException.class,
                () -> parser.parse(header)
        );

        assertEquals("Missing or invalid Authorization header", e.getMessage());
    }

    @Test
    void givenInvalidBase64_whenParse_thenThrowsAuthenticationException() {
        String header = "Basic !!!not-base64!!!";

        AuthenticationException e = assertThrows(
                AuthenticationException.class,
                () -> parser.parse(header)
        );

        assertEquals("Invalid Basic users encoding", e.getMessage());
    }

    @Test
    void givenDecodedStringWithoutColon_whenParse_thenThrowsAuthenticationException() {
        String base64 = Base64.getEncoder()
                .encodeToString("username".getBytes(StandardCharsets.UTF_8));
        String header = "Basic " + base64;

        AuthenticationException e = assertThrows(
                AuthenticationException.class,
                () -> parser.parse(header)
        );

        assertEquals("Invalid Basic users format", e.getMessage());
    }

    @Test
    void givenDecodedStringStartingWithColon_whenParse_thenThrowsAuthenticationException() {
        String base64 = Base64.getEncoder()
                .encodeToString(":password".getBytes(StandardCharsets.UTF_8));
        String header = "Basic " + base64;

        AuthenticationException e = assertThrows(
                AuthenticationException.class,
                () -> parser.parse(header)
        );

        assertEquals("Invalid Basic users format", e.getMessage());
    }

    @Test
    void givenSameUserInPathAndCredentials_whenEnsureSameUser_thenNoException() {
        Credentials credentials = new Credentials("Ara.Simon", "pwd");

        assertDoesNotThrow(() ->
                parser.ensureSameUser("Ara.Simon", credentials)
        );
    }

    @Test
    void givenDifferentUserInPathAndCredentials_whenEnsureSameUser_thenThrowsAuthenticationException() {
        Credentials credentials = new Credentials("Ara.Simon", "pwd");

        AuthenticationException e = assertThrows(
                AuthenticationException.class,
                () -> parser.ensureSameUser("Other.User", credentials)
        );

        assertEquals("Cannot operate on another user's profile", e.getMessage());
    }
}

