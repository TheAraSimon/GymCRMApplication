package org.example.trainerworkloadservice.exception;

public class UnauthorizedAuthException extends RuntimeException {
    public UnauthorizedAuthException(String message) {
        super(message);
    }
}

