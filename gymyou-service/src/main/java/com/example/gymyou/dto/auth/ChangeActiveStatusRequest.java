package com.example.gymyou.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "Activate/Deactivate request")
public class ChangeActiveStatusRequest {

    @NotNull
    @Schema(description = "Is active")
    private Boolean active;
}
