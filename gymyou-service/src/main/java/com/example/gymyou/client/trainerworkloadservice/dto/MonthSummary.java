package com.example.gymyou.client.trainerworkloadservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Monthly workload per year")
public class MonthSummary {
    @Schema(description = "Month")
    private Integer month;

    @Schema(description = "Training summary duration")
    private Integer trainingSummaryDurationInMinutes;
}

