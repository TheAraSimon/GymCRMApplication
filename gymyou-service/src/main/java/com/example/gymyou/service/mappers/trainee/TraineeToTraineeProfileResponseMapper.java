package com.example.gymyou.service.mappers.trainee;

import com.example.gymyou.dto.trainee.TraineeProfileResponse;
import com.example.gymyou.dto.trainer.TrainerProfileSummaryResponse;
import com.example.gymyou.model.Trainee;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@NoArgsConstructor
@Service
public class TraineeToTraineeProfileResponseMapper {
    public TraineeProfileResponse mapTraineeToTraineeProfileResponseMapperWithoutUsername(
            Trainee trainee,
            Set<TrainerProfileSummaryResponse> trainerProfileSummaryResponseSet
    ) {
        TraineeProfileResponse traineeProfileResponse = new TraineeProfileResponse();
        traineeProfileResponse.setFirstName(trainee.getFirstName());
        traineeProfileResponse.setLastName(trainee.getLastName());
        traineeProfileResponse.setDateOfBirth(trainee.getDateOfBirth());
        traineeProfileResponse.setAddress(trainee.getAddress());
        traineeProfileResponse.setActive(trainee.isActive());
        traineeProfileResponse.setTrainers(trainerProfileSummaryResponseSet);
        return traineeProfileResponse;
    }

    public TraineeProfileResponse mapTraineeToTraineeProfileResponseMapperWithUsername(
            Trainee trainee,
            Set<TrainerProfileSummaryResponse> trainerProfileSummaryResponseSet
    ) {
        TraineeProfileResponse traineeProfileResponse = new TraineeProfileResponse();
        traineeProfileResponse.setUsername(trainee.getUsername());
        traineeProfileResponse.setFirstName(trainee.getFirstName());
        traineeProfileResponse.setLastName(trainee.getLastName());
        traineeProfileResponse.setDateOfBirth(trainee.getDateOfBirth());
        traineeProfileResponse.setAddress(trainee.getAddress());
        traineeProfileResponse.setActive(trainee.isActive());
        traineeProfileResponse.setTrainers(trainerProfileSummaryResponseSet);
        return traineeProfileResponse;
    }
}
