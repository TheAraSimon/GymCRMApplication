package com.example.gymyou.dto.auth;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Trainee registration request")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TraineeRegistrationRequest {

    @NotBlank
    @Schema(description = "First name")
    private String firstName;

    @NotBlank
    @Schema(description = "Last name")
    private String lastName;

    @Schema(description = "Date of birth (yyyy-MM-dd)", example = "1990-01-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @PastOrPresent
    private LocalDate dateOfBirth;

    @Schema(description = "Address")
    private String address;
}
