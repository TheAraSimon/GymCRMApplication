package org.example.trainerworkloadservice.exception;

import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import org.example.trainerworkloadservice.dto.ApiErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/workload/events");
    }

    @Test
    void whenTrainerNotFound_thenReturns404() {
        TrainerNotFoundException ex = new TrainerNotFoundException("trainer not found");

        ResponseEntity<ApiErrorResponse> response = handler.handleTrainerNotFound(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertNotNull(body.getTimestamp());
        assertEquals(404, body.getStatus());
        assertEquals("Not Found", body.getError());
        assertEquals("trainer not found", body.getMessage());
        assertEquals("/api/workload/events", body.getPath());
    }

    @Test
    void whenFeignException_thenReturns401() {
        FeignException ex = mock(FeignException.class);
        when(ex.getMessage()).thenReturn("unauthorized");

        ResponseEntity<ApiErrorResponse> response = handler.handleAuthentication(ex, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertNotNull(body.getTimestamp());
        assertEquals(401, body.getStatus());
        assertEquals("Unauthorized", body.getError());
        assertEquals("unauthorized", body.getMessage());
        assertEquals("/api/workload/events", body.getPath());
    }

    @Test
    void whenUnauthorizedAuthException_thenReturns401() {
        UnauthorizedAuthException ex = new UnauthorizedAuthException("no access");

        ResponseEntity<ApiErrorResponse> response = handler.handleAuthentication(ex, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertNotNull(body.getTimestamp());
        assertEquals(401, body.getStatus());
        assertEquals("Unauthorized", body.getError());
        assertEquals("no access", body.getMessage());
        assertEquals("/api/workload/events", body.getPath());
    }

    @Test
    void whenValidationFails_thenReturns400AndFormatsFieldErrors() {
        Object target = new Object();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "req");

        bindingResult.addError(new FieldError("req", "trainerUsername", "bob",
                false, null, null, "must not be blank"));
        bindingResult.addError(new FieldError("req", "durationMinutes", 0,
                false, null, null, "must be greater than 0"));
        bindingResult.addError(new ObjectError("req", "some global error"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ApiErrorResponse> response = handler.handleValidation(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertNotNull(body.getTimestamp());
        assertEquals(400, body.getStatus());
        assertEquals("Bad Request", body.getError());

        String msg = body.getMessage();
        assertTrue(msg.contains("trainerUsername=bob must not be blank"));
        assertTrue(msg.contains("durationMinutes=0 must be greater than 0"));
        assertTrue(msg.contains(", "));

        assertEquals("/api/workload/events", body.getPath());
    }

    @Test
    void whenValidationFailsWithNullRejectedValue_thenFormatsWithoutEquals() {
        Object target = new Object();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "req");

        bindingResult.addError(new FieldError("req", "trainerUsername", null,
                false, null, null, "must not be null"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ApiErrorResponse> response = handler.handleValidation(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertTrue(body.getMessage().contains("trainerUsername must not be null"));
    }

    @Test
    void whenHttpMessageNotReadable_thenReturns400WithIncorrectJsonPrefix() {
        RuntimeException root = new RuntimeException("Unexpected character ('}' (code 125))");
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException(
                "Malformed JSON",
                root,
                new MockHttpInputMessage(new ByteArrayInputStream(new byte[0]))
        );

        ResponseEntity<ApiErrorResponse> response = handler.handleBadRequest(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertEquals(400, body.getStatus());
        assertEquals("Bad Request", body.getError());
        assertTrue(body.getMessage().startsWith("Incorrect JSON request: "));
        assertTrue(body.getMessage().contains("Unexpected character"));
        assertEquals("/api/workload/events", body.getPath());
    }

    @Test
    void whenMethodArgumentTypeMismatch_thenReturns400WithInvalidParameterMessage() {
        MethodArgumentTypeMismatchException ex = new MethodArgumentTypeMismatchException(
                "abc",
                Integer.class,
                "id",
                null,
                new IllegalArgumentException("bad")
        );

        ResponseEntity<ApiErrorResponse> response = handler.handleBadRequest(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertEquals(400, body.getStatus());
        assertEquals("Bad Request", body.getError());
        assertEquals("Invalid parameter 'id': abc", body.getMessage());
    }

    @Test
    void whenMissingRequestParameter_thenReturns400WithMissingParameterMessage() {
        MissingServletRequestParameterException ex =
                new MissingServletRequestParameterException("month", "int");

        ResponseEntity<ApiErrorResponse> response = handler.handleBadRequest(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertEquals("Missing request parameter: month", body.getMessage());
    }

    @Test
    void whenIllegalArgumentException_thenReturns400WithOriginalMessage() {
        IllegalArgumentException ex = new IllegalArgumentException("bad input");

        ResponseEntity<ApiErrorResponse> response = handler.handleBadRequest(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertEquals("bad input", body.getMessage());
    }

    @Test
    void whenDataIntegrityViolation_thenReturns409AndPrefixesMessage() {
        RuntimeException root = new RuntimeException("duplicate key value violates unique constraint");
        DataIntegrityViolationException ex = new DataIntegrityViolationException("constraint", root);

        ResponseEntity<ApiErrorResponse> response = handler.handleConflict(ex, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertEquals(409, body.getStatus());
        assertEquals("Conflict", body.getError());
        assertTrue(body.getMessage().startsWith("Data integrity violation: "));
        assertTrue(body.getMessage().contains("duplicate key value"));
    }

    @Test
    void whenAuthUnavailable_thenReturns503() {
        ServiceUnavailableAuthException ex = new ServiceUnavailableAuthException("auth down");

        ResponseEntity<ApiErrorResponse> response = handler.handleAuthUnavailable(ex, request);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertEquals(503, body.getStatus());
        assertEquals("Service Unavailable", body.getError());
        assertEquals("auth down", body.getMessage());
        assertEquals("/api/workload/events", body.getPath());
    }

    @Test
    void whenUnexpectedException_thenReturns500AndGenericMessage() {
        Exception ex = new RuntimeException("boom");

        ResponseEntity<ApiErrorResponse> response = handler.handleUnexpected(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);

        assertEquals(500, body.getStatus());
        assertEquals("Internal Server Error", body.getError());
        assertEquals("Internal server error", body.getMessage());
        assertEquals("/api/workload/events", body.getPath());
    }
}
