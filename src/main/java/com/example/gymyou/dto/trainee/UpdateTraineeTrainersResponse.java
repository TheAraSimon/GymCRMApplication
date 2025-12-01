package com.example.gymyou.dto.trainee;

import com.example.gymyou.dto.trainer.TrainerProfileSummaryResponse;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Set;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UpdateTraineeTrainersResponse {

    private Set<TrainerProfileSummaryResponse> trainers;
}
