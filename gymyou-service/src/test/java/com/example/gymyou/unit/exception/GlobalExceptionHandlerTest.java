package com.example.gymyou.unit.exception;

import com.example.gymyou.dto.exception.ApiErrorResponse;
import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.exception.GlobalExceptionHandler;
import com.example.gymyou.exception.ReadingCSVException;
import com.example.gymyou.exception.TraineeNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    @Mock
    private HttpServletRequest request;

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        handler = new GlobalExceptionHandler();
        when(request.getRequestURI()).thenReturn("/api/test");
    }

    @Test
    void givenMethodArgumentNotValid_whenHandleValidation_thenReturnsBadRequestWithJoinedFieldMessages() {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "traineeUpdateRequest");

        bindingResult.addError(new FieldError(
                "traineeUpdateRequest",
                "firstName",
                "must not be blank"
        ));
        bindingResult.addError(new FieldError(
                "traineeUpdateRequest",
                "lastName",
                "must not be blank"
        ));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ApiErrorResponse> response = handler.handleValidation(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.BAD_REQUEST.value(), body.getStatus());
        assertEquals(HttpStatus.BAD_REQUEST.getReasonPhrase(), body.getError());
        assertEquals("firstName: must not be blank; lastName: must not be blank", body.getMessage());
        assertEquals("/api/test", body.getPath());
        assertNotNull(body.getTimestamp());
    }

    @Test
    void givenHttpMessageNotReadable_whenHandleHttpMessageNotReadable_thenReturnsBadRequestWithMostSpecificCause() {
        RuntimeException cause = new RuntimeException("Wrong date format");
        HttpInputMessage inputMessage = mock(HttpInputMessage.class);

        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("JSON parse error", cause, inputMessage);

        ResponseEntity<ApiErrorResponse> response = handler.handleHttpMessageNotReadable(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.BAD_REQUEST.value(), body.getStatus());
        assertEquals(HttpStatus.BAD_REQUEST.getReasonPhrase(), body.getError());
        assertEquals("Incorrect JSON request: Wrong date format", body.getMessage());
        assertEquals("/api/test", body.getPath());
    }

    @Test
    void givenIllegalArgumentException_whenHandleBadRequest_thenReturnsBadRequest() {
        IllegalArgumentException ex = new IllegalArgumentException("Bad param");

        ResponseEntity<ApiErrorResponse> response = handler.handleBadRequest(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.BAD_REQUEST.value(), body.getStatus());
        assertEquals(HttpStatus.BAD_REQUEST.getReasonPhrase(), body.getError());
        assertEquals("Bad param", body.getMessage());
        assertEquals("/api/test", body.getPath());
    }

    @Test
    void givenMissingServletRequestParameter_whenHandleBadRequest_thenReturnsBadRequest() {
        MissingServletRequestParameterException ex =
                new MissingServletRequestParameterException("from", "String");

        ResponseEntity<ApiErrorResponse> response = handler.handleBadRequest(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.BAD_REQUEST.value(), body.getStatus());
        assertEquals(HttpStatus.BAD_REQUEST.getReasonPhrase(), body.getError());
        assertEquals(ex.getMessage(), body.getMessage());
        assertEquals("/api/test", body.getPath());
    }

    @Test
    void givenTraineeNotFound_whenHandleNotFound_thenReturnsNotFound() {
        TraineeNotFoundException ex = new TraineeNotFoundException("Trainee not found");

        ResponseEntity<ApiErrorResponse> response = handler.handleNotFound(ex, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.NOT_FOUND.value(), body.getStatus());
        assertEquals(HttpStatus.NOT_FOUND.getReasonPhrase(), body.getError());
        assertEquals("Trainee not found", body.getMessage());
        assertEquals("/api/test", body.getPath());
    }

    @Test
    void givenDataIntegrityViolation_whenHandleConflict_thenReturnsConflictWithMostSpecificCause() {
        RuntimeException cause =
                new RuntimeException("duplicate key value violates unique constraint \"uk_username\"");
        DataIntegrityViolationException ex =
                new DataIntegrityViolationException("constraint violation", cause);

        ResponseEntity<ApiErrorResponse> response = handler.handleConflict(ex, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.CONFLICT.value(), body.getStatus());
        assertEquals(HttpStatus.CONFLICT.getReasonPhrase(), body.getError());
        assertEquals(
                "Data integrity violation: duplicate key value violates unique constraint \"uk_username\"",
                body.getMessage()
        );
        assertEquals("/api/test", body.getPath());
    }

    @Test
    void givenAuthenticationException_whenHandleAuthentication_thenReturnsUnauthorized() {
        AuthenticationException ex = new AuthenticationException("Bad credentials");

        ResponseEntity<ApiErrorResponse> response = handler.handleAuthentication(ex, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.UNAUTHORIZED.value(), body.getStatus());
        assertEquals(HttpStatus.UNAUTHORIZED.getReasonPhrase(), body.getError());
        assertEquals("Bad credentials", body.getMessage());
        assertEquals("/api/test", body.getPath());
    }

    @Test
    void givenResponseStatusException_whenHandleResponseStatus_thenReturnsThatStatus() {
        ResponseStatusException ex =
                new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Trainer workload service is unavailable");

        ResponseEntity<ApiErrorResponse> response = handler.handleResponseStatus(ex, request);

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(503, body.getStatus());
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE.value(), response.getStatusCode().value());
        assertEquals("Trainer workload service is unavailable", body.getMessage());
        assertEquals("/api/test", body.getPath());
    }


    @Test
    void givenReadingCsvException_whenHandleCsvReading_thenReturnsInternalServerError() {
        ReadingCSVException ex = new ReadingCSVException("Failed to read CSV file");

        ResponseEntity<ApiErrorResponse> response = handler.handleCsvReading(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), body.getStatus());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), body.getError());
        assertEquals("Failed to read CSV file", body.getMessage());
        assertEquals("/api/test", body.getPath());
    }

    @Test
    void givenUnexpectedException_whenHandleAll_thenReturnsInternalServerErrorWithPrefixedMessage() {
        Exception ex = new RuntimeException("Boom");

        ResponseEntity<ApiErrorResponse> response = handler.handleAll(ex, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        ApiErrorResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), body.getStatus());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), body.getError());
        assertEquals("Internal server error: Boom", body.getMessage());
        assertEquals("/api/test", body.getPath());
    }
}

