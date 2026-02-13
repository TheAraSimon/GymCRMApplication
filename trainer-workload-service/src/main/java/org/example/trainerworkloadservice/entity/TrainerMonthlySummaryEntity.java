package org.example.trainerworkloadservice.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
        name = "trainer_monthly_summary",
        uniqueConstraints = @UniqueConstraint(columnNames = {"trainer_username", "summary_year", "summary_month"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TrainerMonthlySummaryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "trainer_username", nullable = false)
    private TrainerEntity trainer;

    @Column(name = "summary_year", nullable = false)
    private Integer year;

    @Column(name = "summary_month", nullable = false)
    private Integer month;

    @Column(name = "total_minutes", nullable = false)
    private Integer totalMinutes;
}
