package com.example.gymyou.dto.trainee;

import com.example.gymyou.dto.trainer.TrainerProfileSummaryResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
@Schema(description = "Trainee profile response")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TraineeProfileResponse {

    @Schema(description = "Username")
    private String username;

    @Schema(description = "First name")
    private String firstName;

    @Schema(description = "Last name")
    private String lastName;

    @Schema(description = "Date of birth")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateOfBirth;

    @Schema(description = "Address")
    private String address;

    @Schema(description = "Is profile active")
    private boolean active;

    @Schema(description = "Assigned trainers")
    private Set<TrainerProfileSummaryResponse> trainers;
}
