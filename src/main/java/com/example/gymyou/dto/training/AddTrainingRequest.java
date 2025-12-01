package com.example.gymyou.dto.training;

import com.example.gymyou.model.TrainingTypeName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@ApiModel("Add training request")
public class AddTrainingRequest {

    @NotBlank
    @ApiModelProperty(value = "Trainee username", required = true)
    private String traineeUsername;

    @NotBlank
    @ApiModelProperty(value = "Trainer username", required = true)
    private String trainerUsername;

    @NotBlank
    @ApiModelProperty(value = "Training name", required = true)
    private String trainingName;

    @NotNull
    @ApiModelProperty(value = "Training date", required = true, example = "2025-01-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate trainingDate;

    @NotNull
    @ApiModelProperty(value = "Training type", required = true)
    private TrainingTypeName trainingType;

    @NotNull
    @ApiModelProperty(value = "Duration in minutes", required = true)
    private Integer durationMinutes;
}
