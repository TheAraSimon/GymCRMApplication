package com.example.gymyou.service.mappers.trainer;

import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.model.Trainer;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

@NoArgsConstructor
@Service
public class TrainerEntityToTrainerMapper {
    public Trainer mapTrainerEntityToTrainer(TrainerEntity trainerEntity) {
        Trainer trainer = new Trainer();
        trainer.setFirstName(trainerEntity.getFirstName());
        trainer.setLastName(trainerEntity.getLastName());
        trainer.setUsername(trainerEntity.getUsername());
        trainer.setPassword(trainerEntity.getPassword());
        trainer.setActive(trainerEntity.isActive());
        trainer.setSpecialization(trainerEntity.getSpecialization());
        return trainer;
    }
}
