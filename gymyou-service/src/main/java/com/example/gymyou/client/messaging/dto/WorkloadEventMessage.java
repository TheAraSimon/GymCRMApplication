package com.example.gymyou.client.messaging.dto;

import com.example.gymyou.client.trainerworkloadservice.dto.ActionType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Workload event message for trainer")
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkloadEventMessage {

    @Schema(description = "Event id")
    @NotBlank
    private String eventId;

    @Schema(description = "Occurred at")
    @NotNull
    private Instant occurredAt;

    @Schema(description = "Tx id")
    @NotBlank
    private String txId;

    @Schema(description = "Username")
    @NotBlank
    private String trainerUsername;

    @Schema(description = "First name")
    @NotBlank
    private String trainerFirstName;

    @Schema(description = "Last name")
    @NotBlank
    private String trainerLastName;

    @Schema(description = "Is active")
    @NotNull
    private boolean isActive;

    @Schema(description = "Training date")
    @NotNull
    private LocalDate trainingDate;

    @Schema(description = "Training duration in minutes")
    @NotNull
    @Positive
    private Integer trainingDurationMinutes;

    @Schema(description = "Action type")
    @NotNull
    private ActionType actionType;
}
