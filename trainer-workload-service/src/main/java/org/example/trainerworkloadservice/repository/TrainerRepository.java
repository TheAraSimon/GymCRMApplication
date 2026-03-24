package org.example.trainerworkloadservice.repository;

import org.example.trainerworkloadservice.entity.TrainerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainerRepository extends JpaRepository<TrainerEntity, String> {
}
