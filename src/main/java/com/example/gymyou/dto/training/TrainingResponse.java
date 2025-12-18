package com.example.gymyou.dto.training;

import com.example.gymyou.model.TrainingTypeName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Training response")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TrainingResponse {

    @Schema(description = "Training name")
    private String trainingName;

    @Schema(description = "Training date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate trainingDate;

    @Schema(description = "Training type")
    private TrainingTypeName trainingType;

    @Schema(description = "Training duration (minutes)")
    private Integer trainingDurationMinutes;

    @Schema(description = "Second party name (trainer or trainee full name)")
    private String counterpartyName;
}
