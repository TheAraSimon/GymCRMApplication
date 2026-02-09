package org.example.trainerhoursservice.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class WorkloadEventRequest {
    private String trainerUsername;
    private String trainerFirstName;
    private String trainerLastName;
    private boolean isActive;
    private LocalDate trainingDate;
    private Integer trainingDurationMinutes;
    private ActionType actionType;
}
