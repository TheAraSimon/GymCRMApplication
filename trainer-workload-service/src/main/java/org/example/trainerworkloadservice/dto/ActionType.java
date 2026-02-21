package org.example.trainerworkloadservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Action type")
public enum ActionType {
    ADD,
    DELETE
}