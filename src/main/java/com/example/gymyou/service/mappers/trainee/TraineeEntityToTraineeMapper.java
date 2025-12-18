package com.example.gymyou.service.mappers.trainee;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.model.Trainee;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;

@NoArgsConstructor
@Service
public class TraineeEntityToTraineeMapper {
    public Trainee mapTraineeEntityToTrainee(TraineeEntity traineeEntity) {
        Trainee trainee = new Trainee();
        trainee.setFirstName(traineeEntity.getFirstName());
        trainee.setLastName(traineeEntity.getLastName());
        trainee.setUsername(traineeEntity.getUsername());
        trainee.setPassword(traineeEntity.getPassword());
        trainee.setActive(traineeEntity.isActive());
        trainee.setDateOfBirth(traineeEntity.getDateOfBirth());
        trainee.setAddress(traineeEntity.getAddress());
        return trainee;
    }
}
