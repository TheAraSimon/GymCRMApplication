package com.example.gymyou.dto.trainee;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel("Trainee short representation")
@Data
public class TraineeProfileSummaryResponse {

    @ApiModelProperty("Trainee username")
    private String username;

    @ApiModelProperty("Trainee first name")
    private String firstName;

    @ApiModelProperty("Trainee last name")
    private String lastName;
}
