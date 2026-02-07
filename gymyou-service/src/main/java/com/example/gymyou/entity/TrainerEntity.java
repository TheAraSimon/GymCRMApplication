package com.example.gymyou.entity;

import com.example.gymyou.model.TrainingTypeName;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "trainers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@PrimaryKeyJoinColumn(name = "id", referencedColumnName = "id")
public class TrainerEntity extends UserEntity {
    @Column(name = "specialization")
    @Enumerated(EnumType.STRING)
    private TrainingTypeName specialization;

    @OneToMany(mappedBy = "trainer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TrainingEntity> trainings = new ArrayList<>();

    @ManyToMany(mappedBy = "trainers")
    private Set<TraineeEntity> trainees = new HashSet<>();
}
