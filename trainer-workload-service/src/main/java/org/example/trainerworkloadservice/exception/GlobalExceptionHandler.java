package org.example.trainerworkloadservice.exception;

import feign.FeignException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.dto.ApiErrorResponse;
import org.example.trainerworkloadservice.logging.TransactionContext;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.stream.Collectors;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler {

    private ApiErrorResponse buildError(HttpStatus status, String message, HttpServletRequest request) {
        return new ApiErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI()
        );
    }

    private String txId() {
        String id = TransactionContext.getTransactionId();
        return (id == null || id.isBlank()) ? "-" : id;
    }

    private String formatFieldError(FieldError err) {
        String field = err.getField();
        String msg = err.getDefaultMessage();
        Object rejected = err.getRejectedValue();

        return rejected != null
                ? String.format("%s=%s %s", field, rejected, msg)
                : String.format("%s %s", field, msg);
    }

    @ExceptionHandler(TrainerNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleTrainerNotFound(
            TrainerNotFoundException ex,
            HttpServletRequest request
    ) {
        log.warn("txId={} Trainer not found: {}", txId(), ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request));
    }

    @ExceptionHandler({FeignException.class, UnauthorizedAuthException.class})
    public ResponseEntity<ApiErrorResponse> handleAuthentication(
            Exception ex,
            HttpServletRequest request
    ) {
        log.warn("txId={} Request is not authorized: {}",
                TransactionContext.getTransactionId(), ex.getMessage());
        ApiErrorResponse apiErrorResponseBody = new ApiErrorResponse(
                Instant.now(),
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(apiErrorResponseBody);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining(", "));

        log.warn("txId={} Validation failed: {}", txId(), message);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(buildError(HttpStatus.BAD_REQUEST, message, request));
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            IllegalStateException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ApiErrorResponse> handleBadRequest(
            Exception ex,
            HttpServletRequest request
    ) {
        String message;

        switch (ex) {
            case HttpMessageNotReadableException exception -> {
                Throwable root = exception.getMostSpecificCause();
                message = String.format("Incorrect JSON request: %s", root.getMessage());
            }
            case MethodArgumentTypeMismatchException exception ->
                    message = String.format("Invalid parameter '%s': %s", exception.getName(), exception.getValue());
            case MissingServletRequestParameterException exception ->
                    message = String.format("Missing request parameter: %s", exception.getParameterName());
            case null, default -> {
                assert ex != null;
                message = ex.getMessage();
            }
        }

        log.warn("txId={} Bad request: {}", txId(), message);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(buildError(HttpStatus.BAD_REQUEST, message, request));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConflict(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        Throwable root = ex.getMostSpecificCause();
        String details = root.getMessage();
        String message = String.format("Data integrity violation: %s", details);

        log.warn("txId={} Conflict: {}", txId(), message);

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(buildError(HttpStatus.CONFLICT, message, request));
    }

    @ExceptionHandler(ServiceUnavailableAuthException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthUnavailable(
            ServiceUnavailableAuthException ex,
            HttpServletRequest request
    ) {
        log.warn("txId={} Auth service unavailable: {}", txId(), ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(buildError(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("txId={} Unexpected error", txId(), ex);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request));
    }
}
