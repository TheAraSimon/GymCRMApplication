package com.example.gymyou.service.mappers.trainee;

import com.example.gymyou.dto.trainee.TraineeProfileSummaryResponse;
import com.example.gymyou.model.Trainee;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

@NoArgsConstructor
@Service
public class TraineeToTraineeProfileSummaryResponseMapper {
    public TraineeProfileSummaryResponse mapTraineeToTraineeProfileSummaryResponse(Trainee trainee) {
        TraineeProfileSummaryResponse traineeProfileSummaryResponse = new TraineeProfileSummaryResponse();
        traineeProfileSummaryResponse.setUsername(trainee.getUsername());
        traineeProfileSummaryResponse.setFirstName(trainee.getFirstName());
        traineeProfileSummaryResponse.setLastName(trainee.getLastName());
        return traineeProfileSummaryResponse;
    }
}
