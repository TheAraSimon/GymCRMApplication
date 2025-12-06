package com.example.gymyou.dto.auth;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@ApiModel("Change password request")
public class ChangePasswordRequest {
    @NotBlank
    @ApiModelProperty("Username")
    private String username;

    @NotBlank
    @ApiModelProperty(value = "New password", required = true)
    private String newPassword;
}
