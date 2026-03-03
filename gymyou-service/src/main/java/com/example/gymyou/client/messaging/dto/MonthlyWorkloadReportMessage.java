package com.example.gymyou.client.messaging.dto;

import com.example.gymyou.client.trainerworkloadservice.dto.YearSummary;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@Schema(description = "Trainer monthly workload response message")
public class MonthlyWorkloadReportMessage {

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
    private boolean trainerStatus;

    @Schema(description = "Workload")
    @NotNull
    private List<YearSummary> years;
}
