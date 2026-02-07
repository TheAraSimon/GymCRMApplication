package com.example.gymyou.dto.trainer;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Trainer trainings filter")
public class TrainerTrainingsFilterRequest {

    @Schema(description = "Period from (inclusive)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fromDate;

    @Schema(description = "Period to (inclusive)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate toDate;

    @Schema(description = "Trainee name (first or last, substring)")
    private String traineeName;
}
