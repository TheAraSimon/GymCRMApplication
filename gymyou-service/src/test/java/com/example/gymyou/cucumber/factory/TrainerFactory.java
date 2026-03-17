package com.example.gymyou.cucumber.factory;

import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.model.TrainingTypeName;

public final class TrainerFactory {

    private TrainerFactory() {
    }

    public static TrainerEntity create(
            String username,
            String firstName,
            String lastName,
            TrainingTypeName specialization,
            boolean active
    ) {

        TrainerEntity trainer = new TrainerEntity();

        trainer.setUsername(username);
        trainer.setFirstName(firstName);
        trainer.setLastName(lastName);
        trainer.setPassword("encoded-password");
        trainer.setSpecialization(specialization);
        trainer.setActive(active);

        return trainer;
    }

    public static TrainerEntity fitnessTrainer(String username) {
        return create(
                username,
                extractFirstName(username),
                extractLastName(username),
                TrainingTypeName.FITNESS,
                true
        );
    }

    private static String extractFirstName(String username) {
        int dot = username.indexOf('.');
        return dot > 0
                ? username.substring(0, dot)
                : username;
    }

    private static String extractLastName(String username) {
        int dot = username.indexOf('.');
        if (dot > 0 && dot < username.length() - 1) {
            String lastName = username.substring(dot + 1);
            return lastName.replaceAll("\\d+$", "");
        }
        return "User";
    }
}