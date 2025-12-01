package com.example.gymyou.dto.auth;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@ApiModel("Login request")
public class LoginRequest {

    @NotBlank
    @ApiModelProperty(value = "Username", required = true)
    private String username;

    @NotBlank
    @ApiModelProperty(value = "Password", required = true)
    private String password;
}
