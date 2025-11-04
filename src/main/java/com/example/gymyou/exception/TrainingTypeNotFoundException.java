package com.example.gymyou.exception;

public class TrainingTypeNotFoundException extends RuntimeException{
    public TrainingTypeNotFoundException(String message) {
        super(message);
    }
}
