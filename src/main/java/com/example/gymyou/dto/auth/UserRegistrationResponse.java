package com.example.gymyou.dto.auth;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@ApiModel("Registration response with credentials")
public class UserRegistrationResponse {

    @ApiModelProperty(value = "Generated username", required = true)
    private String username;

    @ApiModelProperty(value = "Generated password", required = true)
    private String password;
}
