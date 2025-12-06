package com.example.gymyou.service.mappers.trainer;

import com.example.gymyou.dto.trainee.TraineeProfileSummaryResponse;
import com.example.gymyou.dto.trainer.TrainerProfileResponse;
import com.example.gymyou.model.Trainer;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@NoArgsConstructor
@Service
public class TrainerToTrainerProfileResponseMapper {
    public TrainerProfileResponse mapTrainerToTrainerProfileResponseMapperWithoutUsername (
            Trainer trainer,
            Set<TraineeProfileSummaryResponse> traineeProfileSummaryResponseSet
    ) {
        TrainerProfileResponse trainerProfileResponse = new TrainerProfileResponse();
        trainerProfileResponse.setFirstName(trainer.getFirstName());
        trainerProfileResponse.setLastName(trainer.getLastName());
        trainerProfileResponse.setSpecialization(trainer.getSpecialization());
        trainerProfileResponse.setActive(trainer.isActive());
        trainerProfileResponse.setTrainees(traineeProfileSummaryResponseSet);
        return trainerProfileResponse;
    }

    public TrainerProfileResponse mapTrainerToTrainerProfileResponseMapperWithUsername (
            Trainer trainer,
            Set<TraineeProfileSummaryResponse> traineeProfileSummaryResponseSet
    ) {
        TrainerProfileResponse trainerProfileResponse = new TrainerProfileResponse();
        trainerProfileResponse.setUsername(trainer.getUsername());
        trainerProfileResponse.setFirstName(trainer.getFirstName());
        trainerProfileResponse.setLastName(trainer.getLastName());
        trainerProfileResponse.setSpecialization(trainer.getSpecialization());
        trainerProfileResponse.setActive(trainer.isActive());
        trainerProfileResponse.setTrainees(traineeProfileSummaryResponseSet);
        return trainerProfileResponse;
    }
}
