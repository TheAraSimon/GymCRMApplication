package org.example.trainerhoursservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class MonthSummary {
    private Integer month;
    private Integer trainingSummaryDuration;
}
