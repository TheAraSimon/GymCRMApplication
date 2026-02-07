package com.example.gymyou.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Login request")
public class LoginRequest {

    @NotBlank
    @Schema(description = "Username")
    private String username;

    @NotBlank
    @Schema(description = "Password")
    private String password;
}
