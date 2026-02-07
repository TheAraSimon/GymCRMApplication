package com.example.gymyou.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Change password request")
public class ChangePasswordRequest {
    @NotBlank
    @Schema(description = "Username")
    private String username;

    @NotBlank
    @Schema(description = "Old password")
    private String oldPassword;

    @NotBlank
    @Schema(description = "New password")
    private String newPassword;
}
