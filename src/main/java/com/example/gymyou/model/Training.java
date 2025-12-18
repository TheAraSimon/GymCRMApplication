package com.example.gymyou.model;

import lombok.*;

import java.time.LocalDate;

@Data
public class Training {
    private Long id;
    private Long traineeId;
    private Long trainerId;
    private String trainingName;
    private TrainingTypeName trainingType;
    private LocalDate trainingDate;
    private Integer trainingDurationMinutes;

    private String trainerName;
    private String traineeName;
}
