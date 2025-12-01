package com.example.gymyou.dto.auth;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@ApiModel("Activate/Deactivate request")
public class ChangeActiveStatusRequest {

    @NotNull
    @ApiModelProperty(value = "Is active", required = true)
    private Boolean active;
}
