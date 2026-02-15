package org.example.trainerworkloadservice.service;

import org.example.trainerworkloadservice.exception.ServiceUnavailableAuthException;
import org.example.trainerworkloadservice.exception.UnauthorizedAuthException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TokenIntrospectionServiceTest {

    @Mock
    private GymyouTokenValidationClient client;

    private TokenIntrospectionService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new TokenIntrospectionService(client);
    }

    @Test
    void given2xxResponse_whenValidate_thenDoesNothing() {
        when(client.validateToken()).thenReturn(ResponseEntity.noContent().build());

        assertDoesNotThrow(() -> service.validate());

        verify(client).validateToken();
        verifyNoMoreInteractions(client);
    }

    @Test
    void given200Response_whenValidate_thenDoesNothing() {
        when(client.validateToken()).thenReturn(ResponseEntity.ok().build());

        assertDoesNotThrow(() -> service.validate());

        verify(client).validateToken();
        verifyNoMoreInteractions(client);
    }

    @Test
    void given401Response_whenValidate_thenThrowsUnauthorizedAuthException() {
        when(client.validateToken()).thenReturn(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());

        UnauthorizedAuthException ex =
                assertThrows(UnauthorizedAuthException.class, () -> service.validate());

        assertEquals("Unauthorized", ex.getMessage());

        verify(client).validateToken();
        verifyNoMoreInteractions(client);
    }

    @Test
    void given403Response_whenValidate_thenThrowsServiceUnavailableAuthException() {
        when(client.validateToken()).thenReturn(ResponseEntity.status(HttpStatus.FORBIDDEN).build());

        ServiceUnavailableAuthException ex =
                assertThrows(ServiceUnavailableAuthException.class, () -> service.validate());

        assertEquals("TokenIntrospectionService service is unavailable", ex.getMessage());

        verify(client).validateToken();
        verifyNoMoreInteractions(client);
    }

    @Test
    void given500Response_whenValidate_thenThrowsServiceUnavailableAuthException() {
        when(client.validateToken()).thenReturn(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());

        ServiceUnavailableAuthException ex =
                assertThrows(ServiceUnavailableAuthException.class, () -> service.validate());

        assertEquals("TokenIntrospectionService service is unavailable", ex.getMessage());

        verify(client).validateToken();
        verifyNoMoreInteractions(client);
    }

    @Test
    void whenFallbackCalledWithThrowable_thenThrowsServiceUnavailableAuthException() {
        ServiceUnavailableAuthException ex =
                assertThrows(ServiceUnavailableAuthException.class,
                        () -> service.fallback(new RuntimeException("boom")));

        assertEquals("TokenIntrospectionService service is unavailable", ex.getMessage());

        verifyNoInteractions(client);
    }

    @Test
    void whenFallbackCalledWithNull_thenThrowsServiceUnavailableAuthException() {
        ServiceUnavailableAuthException ex =
                assertThrows(ServiceUnavailableAuthException.class,
                        () -> service.fallback(null));

        assertEquals("TokenIntrospectionService service is unavailable", ex.getMessage());

        verifyNoInteractions(client);
    }
}
