package com.example.gymyou.dto.training;

import com.example.gymyou.model.TrainingTypeName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Add training request")
public class AddTrainingRequest {

    @NotBlank
    @Schema(description = "Trainee username")
    private String traineeUsername;

    @NotBlank
    @Schema(description = "Trainer username")
    private String trainerUsername;

    @NotBlank
    @Schema(description = "Training name")
    private String trainingName;

    @NotNull
    @Schema(description = "Training date", example = "2025-01-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate trainingDate;

    @NotNull
    @Schema(description = "Training type")
    private TrainingTypeName trainingType;

    @NotNull
    @Schema(description = "Duration in minutes")
    private Integer durationMinutes;
}
