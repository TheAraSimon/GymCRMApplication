package com.example.gymyou.service.training;

import java.time.LocalDate;

public record TrainerFilter(LocalDate fromDate, LocalDate toDate, String traineeName) {
    public static TrainerFilter empty() {
        return new TrainerFilter(null, null, null);
    }
}
