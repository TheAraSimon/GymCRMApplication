package com.example.gymyou.service.mappers.trainer;

import com.example.gymyou.dto.trainer.TrainerProfileSummaryResponse;
import com.example.gymyou.model.Trainer;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

@NoArgsConstructor
@Service
public class TrainerToTrainerProfileSummaryResponseMapper {
    public TrainerProfileSummaryResponse mapTrainerToTrainerProfileSummaryResponse(Trainer trainer) {
        TrainerProfileSummaryResponse trainerProfileSummaryResponse = new TrainerProfileSummaryResponse();
        trainerProfileSummaryResponse.setUsername(trainer.getUsername());
        trainerProfileSummaryResponse.setFirstName(trainer.getFirstName());
        trainerProfileSummaryResponse.setLastName(trainer.getLastName());
        trainerProfileSummaryResponse.setSpecialization(trainer.getSpecialization());
        return trainerProfileSummaryResponse;
    }
}
