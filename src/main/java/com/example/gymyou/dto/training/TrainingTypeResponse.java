package com.example.gymyou.dto.training;

import com.example.gymyou.model.TrainingTypeName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@ApiModel("Training type response")
public class TrainingTypeResponse {

    @ApiModelProperty("Training type name")
    private TrainingTypeName name;
}
