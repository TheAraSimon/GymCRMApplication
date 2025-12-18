package com.example.gymyou.dto.trainer;

import com.example.gymyou.dto.trainee.TraineeProfileSummaryResponse;
import com.example.gymyou.model.TrainingTypeName;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Set;

@Data
@Schema(description = "Trainer profile response")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TrainerProfileResponse {

    @Schema(description = "Username")
    private String username;

    @Schema(description = "First name")
    private String firstName;

    @Schema(description = "Last name")
    private String lastName;

    @Schema(description = "Specialization")
    private TrainingTypeName specialization;

    @Schema(description = "Is active")
    private boolean active;

    @Schema(description = "Trainees list")
    private Set<TraineeProfileSummaryResponse> trainees;
}
