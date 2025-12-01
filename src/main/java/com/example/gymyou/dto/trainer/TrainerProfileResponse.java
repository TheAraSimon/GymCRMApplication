package com.example.gymyou.dto.trainer;

import com.example.gymyou.dto.trainee.TraineeProfileSummaryResponse;
import com.example.gymyou.model.TrainingTypeName;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

@Data
@ApiModel("Trainer profile response")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TrainerProfileResponse {

    @ApiModelProperty("Username")
    private String username;

    @ApiModelProperty("First name")
    private String firstName;

    @ApiModelProperty("Last name")
    private String lastName;

    @ApiModelProperty("Specialization")
    private TrainingTypeName specialization;

    @ApiModelProperty("Is active")
    private boolean active;

    @ApiModelProperty("Trainees list")
    private Set<TraineeProfileSummaryResponse> trainees;
}
