package com.example.gymyou.dto.trainer;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@Schema(description = "Trainers list response")
public class TrainersListResponse {

    @Schema(description = "Trainers")
    private List<TrainerProfileSummaryResponse> trainers;
}
