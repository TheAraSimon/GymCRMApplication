package com.example.gymyou.dto.trainee;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "Update trainee trainers list request")
public class UpdateTraineeTrainersRequest {

    @NotEmpty
    @Schema(description = "List of trainer usernames")
    private List<String> trainerUsernames;
}
