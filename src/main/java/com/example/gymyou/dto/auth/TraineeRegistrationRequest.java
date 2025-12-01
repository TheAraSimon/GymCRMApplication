package com.example.gymyou.dto.auth;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

import java.time.LocalDate;

@Data
@ApiModel("Trainee registration request")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TraineeRegistrationRequest {

    @NotBlank
    @ApiModelProperty(value = "First name", required = true)
    private String firstName;

    @NotBlank
    @ApiModelProperty(value = "Last name", required = true)
    private String lastName;

    @ApiModelProperty(value = "Date of birth (yyyy-MM-dd)", example = "1990-01-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent
    private LocalDate dateOfBirth;

    @ApiModelProperty(value = "Address")
    private String address;
}
