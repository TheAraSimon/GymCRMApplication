package com.example.gymyou.dto.training;

import com.example.gymyou.model.TrainingTypeName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;

@Data
@ApiModel("Training response")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TrainingResponse {

    @ApiModelProperty("Training name")
    private String trainingName;

    @ApiModelProperty("Training date")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate trainingDate;

    @ApiModelProperty("Training type")
    private TrainingTypeName trainingType;

    @ApiModelProperty("Training duration (minutes)")
    private Integer trainingDurationMinutes;

    @ApiModelProperty("Second party name (trainer or trainee full name)")
    private String counterpartyName;
}
