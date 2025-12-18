package com.example.gymyou.dto.trainee;

import com.example.gymyou.model.TrainingTypeName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Trainee trainings filter")
public class TraineeTrainingsFilterRequest {

    @Schema(description = "Period from (inclusive)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fromDate;

    @Schema(description = "Period to (inclusive)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate toDate;

    @Schema(description = "Trainer name (first or last, substring)")
    private String trainerName;

    @Schema(description = "Training type")
    private TrainingTypeName trainingType;
}
