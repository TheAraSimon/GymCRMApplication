package com.example.gymyou.dto.auth;

import com.example.gymyou.model.TrainingTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@Schema(description = "Trainer registration request")
public class TrainerRegistrationRequest {

    @NotBlank
    @Schema(description = "First name")
    private String firstName;

    @NotBlank
    @Schema(description = "Last name")
    private String lastName;

    @NotNull
    @Schema(description = "Specialization (training type)", example = "FITNESS")
    private TrainingTypeName specialization;
}
