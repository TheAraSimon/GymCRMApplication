package com.example.gymyou.dto.trainee;

import com.example.gymyou.model.TrainingTypeName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;

@Data
@ApiModel("Trainee trainings filter")
public class TraineeTrainingsFilterRequest {

    @ApiModelProperty("Period from (inclusive)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fromDate;

    @ApiModelProperty("Period to (inclusive)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate toDate;

    @ApiModelProperty("Trainer name (first or last, substring)")
    private String trainerName;

    @ApiModelProperty("Training type")
    private TrainingTypeName trainingType;
}
