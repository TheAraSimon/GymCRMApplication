package com.example.gymyou.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class Trainer {
    private Long id;
    private Long userId;
    private Long specializationTypeId;
}
