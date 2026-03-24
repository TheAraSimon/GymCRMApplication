package org.example.trainerworkloadservice.document;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingMonthSummary {

    @NotNull
    private Integer month;

    @NotNull
    @Min(0)
    private Integer trainingsSummaryDurationInMinutes;
}