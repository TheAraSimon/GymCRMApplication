package org.example.trainerworkloadservice.document;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainingYearSummary {

    @NotNull
    private Integer year;

    @Valid
    @NotNull
    @Builder.Default
    private List<TrainingMonthSummary> months = new ArrayList<>();
}