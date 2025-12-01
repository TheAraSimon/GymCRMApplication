package com.example.gymyou.dto.auth;

import com.example.gymyou.model.TrainingTypeName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@ApiModel("Trainer registration request")
public class TrainerRegistrationRequest {

    @NotBlank
    @ApiModelProperty(value = "First name", required = true)
    private String firstName;

    @NotBlank
    @ApiModelProperty(value = "Last name", required = true)
    private String lastName;

    @NotNull
    @ApiModelProperty(value = "Specialization (training type)", required = true,
            example = "FITNESS")
    private TrainingTypeName specialization;
}
