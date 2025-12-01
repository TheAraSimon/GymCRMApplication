package com.example.gymyou.dto.trainer;

import com.example.gymyou.model.TrainingTypeName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@ApiModel("Update trainer profile request")
public class TrainerUpdateRequest {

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

    @NotNull
    @ApiModelProperty(value = "Is active", required = true)
    private Boolean active;
}
