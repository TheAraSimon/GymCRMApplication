package com.example.gymyou.dto.trainee;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@ApiModel("Update trainee profile request")
public class TraineeUpdateRequest {

    @NotBlank
    @ApiModelProperty(value = "First name", required = true)
    private String firstName;

    @NotBlank
    @ApiModelProperty(value = "Last name", required = true)
    private String lastName;

    @ApiModelProperty(value = "Date of birth")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;

    @ApiModelProperty(value = "Address")
    private String address;

    @NotNull
    @ApiModelProperty(value = "Is active", required = true)
    private Boolean active;
}
