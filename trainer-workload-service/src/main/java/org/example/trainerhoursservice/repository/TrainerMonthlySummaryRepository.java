package org.example.trainerhoursservice.repository;

import org.example.trainerhoursservice.entity.TrainerMonthlySummaryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TrainerMonthlySummaryRepository extends JpaRepository<TrainerMonthlySummaryEntity, Long> {
    Optional<TrainerMonthlySummaryEntity> findByTrainerUsernameAndYearAndMonth(String username, Integer year, Integer month);

    @Query("""
               select s.year, s.month, s.totalMinutes
               from TrainerMonthlySummaryEntity s
               where s.trainer.username = :username
               order by s.year, s.month
            """)
    List<Object[]> findYearMonthTotals(@Param("username") String username);
}
