package com.example.gymyou.repository;

import com.example.gymyou.entity.TraineeEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TraineeRepository extends JpaRepository<TraineeEntity, Long> {
    Optional<TraineeEntity> findByUsername(String username);

    List<TraineeEntity> findByFirstNameAndLastName(String firstName, String lastName);

    @EntityGraph(attributePaths = {"trainers"})
    Optional<TraineeEntity> findWithTrainersByUsername(String username);
}
