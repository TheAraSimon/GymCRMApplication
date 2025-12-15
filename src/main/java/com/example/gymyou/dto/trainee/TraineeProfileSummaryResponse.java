package com.example.gymyou.dto.trainee;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "Trainee short representation")
@Data
public class TraineeProfileSummaryResponse {

    @Schema(description = "Trainee username")
    private String username;

    @Schema(description = "Trainee first name")
    private String firstName;

    @Schema(description = "Trainee last name")
    private String lastName;
}
