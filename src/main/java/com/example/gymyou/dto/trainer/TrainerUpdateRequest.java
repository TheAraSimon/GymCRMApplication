package com.example.gymyou.dto.trainer;

import com.example.gymyou.model.TrainingTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Update trainer profile request")
public class TrainerUpdateRequest {

    @NotBlank
    @Schema(description = "First name")
    private String firstName;

    @NotBlank
    @Schema(description = "Last name")
    private String lastName;

    @NotNull
    @Schema(description = "Specialization (training type)", example = "FITNESS")
    private TrainingTypeName specialization;

    @NotNull
    @Schema(description = "Is active")
    private Boolean active;
}
