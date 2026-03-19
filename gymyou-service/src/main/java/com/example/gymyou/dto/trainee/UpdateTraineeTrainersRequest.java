package com.example.gymyou.dto.trainee;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "Update trainee trainers list request")
public class UpdateTraineeTrainersRequest {

    @NotNull
    @Schema(description = "List of trainer usernames")
    private List<String> trainerUsernames;
}
