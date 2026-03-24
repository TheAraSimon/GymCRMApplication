package com.example.gymyou.client.trainerworkloadservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Schema(description = "Yearly workload")
public class YearSummary {
    @Schema(description = "Year")
    private Integer year;

    @Schema(description = "Months")
    private List<MonthSummary> months;
}
