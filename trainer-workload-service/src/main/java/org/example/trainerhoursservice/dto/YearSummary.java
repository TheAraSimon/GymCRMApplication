package org.example.trainerhoursservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class YearSummary {
    private Integer year;
    private List<MonthSummary> months;
}
