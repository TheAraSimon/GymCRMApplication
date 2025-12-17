package com.example.gymyou.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@Schema(description = "Login response")
@AllArgsConstructor
public class LoginResponse {

    @NotBlank
    @Schema(description = "Access token")
    private String accessToken;
}
