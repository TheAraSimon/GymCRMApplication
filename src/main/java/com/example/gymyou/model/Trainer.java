package com.example.gymyou.model;

import lombok.*;

@Data
@EqualsAndHashCode(callSuper = true)
public class Trainer extends User {
    private TrainingTypeName specialization;
}
