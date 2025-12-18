package com.example.gymyou.repository;

import com.example.gymyou.entity.TrainerEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TrainerRepository extends JpaRepository<TrainerEntity, Long> {
    Optional<TrainerEntity> findByUsername(String username);

    List<TrainerEntity> findByFirstNameAndLastName(String firstName, String lastName);

    @Query("""
                select tre
                from TrainerEntity tre
                where not exists (
                    select 1
                    from TraineeEntity t join t.trainers tt
                    where t.username = :username and tt.id = tre.id
                )
            """)
    List<TrainerEntity> findNotAssignedToTrainee(@Param("username") String username);

    @EntityGraph(attributePaths = {"trainees"})
    Optional<TrainerEntity> findWithTraineesByUsername(String username);
}
