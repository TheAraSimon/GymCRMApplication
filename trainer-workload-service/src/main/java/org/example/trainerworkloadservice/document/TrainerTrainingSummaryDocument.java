package org.example.trainerworkloadservice.document;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "trainer_training_summary")
@CompoundIndexes({
        @CompoundIndex(
                name = "trainer_first_last_idx",
                def = "{'trainerFirstName': 1, 'trainerLastName': 1}"
        )
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainerTrainingSummaryDocument {

    @Id
    private String id;

    @Indexed(unique = true)
    @NotBlank
    private String trainerUsername;

    @NotBlank
    private String trainerFirstName;

    @NotBlank
    private String trainerLastName;

    @NotNull
    private Boolean trainerStatus;

    @Valid
    @NotNull
    @Builder.Default
    private List<TrainingYearSummary> years = new ArrayList<>();
}
