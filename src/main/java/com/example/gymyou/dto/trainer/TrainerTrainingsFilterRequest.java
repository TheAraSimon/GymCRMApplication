package com.example.gymyou.dto.trainer;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;

@Data
@ApiModel("Trainer trainings filter")
public class TrainerTrainingsFilterRequest {

    @ApiModelProperty("Period from (inclusive)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fromDate;

    @ApiModelProperty("Period to (inclusive)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate toDate;

    @ApiModelProperty("Trainee name (first or last, substring)")
    private String traineeName;
}
