package com.example.gymyou.dto.trainee;

import com.example.gymyou.dto.trainer.TrainerProfileSummaryResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Update trainee trainers response")
public class UpdateTraineeTrainersResponse {

    @Schema(description = "Trainers")
    private Set<TrainerProfileSummaryResponse> trainers;
}
