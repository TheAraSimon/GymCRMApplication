package com.example.gymyou.dto.trainer;

import com.example.gymyou.model.TrainingTypeName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("Trainer short representation")
public class TrainerProfileSummaryResponse {

    @ApiModelProperty("Trainer username")
    private String username;

    @ApiModelProperty("Trainer first name")
    private String firstName;

    @ApiModelProperty("Trainer last name")
    private String lastName;

    @ApiModelProperty("Trainer specialization")
    private TrainingTypeName specialization;
}
