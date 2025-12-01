package com.example.gymyou.dto.trainer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@ApiModel("Trainers list response")
public class TrainersListResponse {

    @ApiModelProperty("Trainers")
    private List<TrainerProfileSummaryResponse> trainers;
}
