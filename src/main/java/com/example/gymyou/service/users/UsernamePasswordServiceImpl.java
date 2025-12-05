package com.example.gymyou.service.users;

import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@AllArgsConstructor
@Service
public class UsernamePasswordServiceImpl implements UsernamePasswordService {
    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;

    @Override
    public String generateUsername(String firstName, String lastName) {
        String username = String.format("%s.%s", capitalize(firstName), capitalize(lastName));
        int duplicatesOfTrainees = traineeRepository.findByFirstNameAndLastName(firstName, lastName).size();
        int duplicatesOfTrainers = trainerRepository.findByFirstNameAndLastName(firstName, lastName).size();
        int totalDuplicates = duplicatesOfTrainees + duplicatesOfTrainers;
        if (totalDuplicates == 0) {
            return username;
        }
        return username + (totalDuplicates + 1);
    }

    @Override
    public String generatePassword() {
        final String possibleChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom secureRandom = new SecureRandom();
        StringBuilder password = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            password.append(possibleChars.charAt(secureRandom.nextInt(possibleChars.length())));
        }
        return password.toString();
    }

    private static String capitalize(String string) {
        String trimmedString = string.trim();
        if (trimmedString.isEmpty()) {
            throw new IllegalArgumentException("Name part must not be blank");
        }
        trimmedString = trimmedString.replaceAll("[^\\p{L}]+", "");
        if (trimmedString.isEmpty()) {
            throw new IllegalArgumentException("Name part contains only no valid characters");
        }
        return Character.toUpperCase(trimmedString.charAt(0)) + trimmedString.substring(1).toLowerCase();
    }
}
