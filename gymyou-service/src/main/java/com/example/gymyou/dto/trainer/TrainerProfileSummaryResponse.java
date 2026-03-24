package com.example.gymyou.dto.trainer;

import com.example.gymyou.model.TrainingTypeName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Trainer short representation")
public class TrainerProfileSummaryResponse {

    @Schema(description = "Trainer username")
    private String username;

    @Schema(description = "Trainer first name")
    private String firstName;

    @Schema(description = "Trainer last name")
    private String lastName;

    @Schema(description = "Trainer specialization")
    private TrainingTypeName specialization;
}
