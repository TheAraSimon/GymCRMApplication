package com.example.gymyou.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Registration response with credentials")
public class UserRegistrationResponse {

    @Schema(description = "Generated username")
    private String username;

    @Schema(description = "Generated password")
    private String password;
}
