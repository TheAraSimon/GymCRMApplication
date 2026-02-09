package org.example.trainerhoursservice.repository;

import org.example.trainerhoursservice.entity.TrainerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainerRepository extends JpaRepository<TrainerEntity, String> {
}
