package com.example.gymyou.dto.trainee;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Update trainee profile request")
public class TraineeUpdateRequest {

    @NotBlank
    @Schema(description = "First name")
    private String firstName;

    @NotBlank
    @Schema(description = "Last name")
    private String lastName;

    @Schema(description = "Date of birth")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;

    @Schema(description = "Address")
    private String address;

    @NotNull
    @Schema(description = "Is active")
    private Boolean active;
}
