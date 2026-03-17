package com.example.gymyou.cucumber.factory;

import com.example.gymyou.entity.TraineeEntity;

public final class TraineeFactory {

    private TraineeFactory() {
    }

    public static TraineeEntity create(
            String username,
            String firstName,
            String lastName,
            boolean active
    ) {
        TraineeEntity trainee = new TraineeEntity();

        trainee.setUsername(username);
        trainee.setFirstName(firstName);
        trainee.setLastName(lastName);
        trainee.setPassword("encoded-password");
        trainee.setActive(active);

        return trainee;
    }
}