package com.example.gymyou.dto.trainee;

import com.example.gymyou.dto.trainer.TrainerProfileSummaryResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
@ApiModel("Trainee profile response")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TraineeProfileResponse {

    @ApiModelProperty("Username")
    private String username;

    @ApiModelProperty("First name")
    private String firstName;

    @ApiModelProperty("Last name")
    private String lastName;

    @ApiModelProperty("Date of birth")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;

    @ApiModelProperty("Address")
    private String address;

    @ApiModelProperty("Is profile active")
    private boolean active;

    @ApiModelProperty("Assigned trainers")
    private Set<TrainerProfileSummaryResponse> trainers;
}
