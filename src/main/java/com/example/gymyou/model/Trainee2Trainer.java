package com.example.gymyou.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class Trainee2Trainer {
    private Long id;
    private Long traineeId;
    private Long trainerId;
}
