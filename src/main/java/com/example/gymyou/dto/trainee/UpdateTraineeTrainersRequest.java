package com.example.gymyou.dto.trainee;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("Update trainee trainers list request")
public class UpdateTraineeTrainersRequest {

    @NotEmpty
    @ApiModelProperty(value = "List of trainer usernames", required = true)
    private List<String> trainerUsernames;
}
