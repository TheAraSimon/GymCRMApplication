package com.example.gymyou.service.training;

import com.example.gymyou.model.TrainingTypeName;

import java.time.LocalDate;

public record TraineeFilter(LocalDate fromDate, LocalDate toDate, String trainerName, TrainingTypeName trainingType) {
    public static TraineeFilter empty() {
        return new TraineeFilter(null, null, null, null);
    }
}