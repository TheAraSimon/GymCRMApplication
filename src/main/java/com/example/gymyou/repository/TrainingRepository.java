package com.example.gymyou.repository;

import com.example.gymyou.entity.TrainingEntity;
import com.example.gymyou.model.TrainingTypeName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TrainingRepository extends JpaRepository<TrainingEntity, Long> {
    @Query("""
                select t
                from TrainingEntity t
                join fetch t.trainee trn
                join fetch t.trainer trr
                where trn.username = :username
                  and (:fromDate is null or t.trainingDate >= :fromDate)
                  and (:toDate   is null or t.trainingDate <= :toDate)
                  and (:trainerName is null or
                       trr.firstName like concat('%', :trainerName, '%') or
                       trr.lastName  like concat('%', :trainerName, '%'))
                  and (:trainingType is null or t.trainingType = :trainingType)
            """)
    List<TrainingEntity> findTraineeTrainings(
            @Param("username") String traineeUsername,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("trainerName") String trainerName,
            @Param("trainingType") TrainingTypeName trainingType
    );

    @Query("""
                select t
                from TrainingEntity t
                join fetch t.trainer trr
                join fetch t.trainee trn
                where trr.username = :username
                  and (:fromDate is null or t.trainingDate >= :fromDate)
                  and (:toDate   is null or t.trainingDate <= :toDate)
                  and (:traineeName is null or
                       trn.firstName like concat('%', :traineeName, '%') or
                       trn.lastName  like concat('%', :traineeName, '%'))
            """)
    List<TrainingEntity> findTrainerTrainings(
            @Param("username") String trainerUsername,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate,
            @Param("traineeName") String traineeName
    );
}
