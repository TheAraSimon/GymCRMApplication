package org.example.trainerworkloadservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Schema(description = "Trainer monthly workload response")
@Builder
public class MonthlyWorkloadResponse {
    @Schema(description = "Username")
    private String trainerUsername;

    @Schema(description = "First name")
    private String trainerFirstName;

    @Schema(description = "Last name")
    private String trainerLastName;

    @Schema(description = "Is active")
    private boolean trainerStatus;

    @Schema(description = "Workload")
    private List<YearSummary> years;
}
