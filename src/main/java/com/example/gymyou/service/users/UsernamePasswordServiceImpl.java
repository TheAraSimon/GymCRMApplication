package com.example.gymyou.service.users;

import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@AllArgsConstructor
@Service
public class UsernamePasswordServiceImpl implements UsernamePasswordService {
    private TraineeRepository traineeRepository;
    private TrainerRepository trainerRepository;

    @Override
    public String generateUsername(String firstName, String lastName) {
        String baseUsername = String.format("%s.%s", capitalize(firstName), capitalize(lastName));
        List<String> usernames = new ArrayList<>();

        traineeRepository.findByFirstNameAndLastName(firstName, lastName)
                .stream()
                .map(UserEntity::getUsername)
                .filter(Objects::nonNull)
                .forEach(usernames::add);

        trainerRepository.findByFirstNameAndLastName(firstName, lastName)
                .stream()
                .map(UserEntity::getUsername)
                .filter(Objects::nonNull)
                .forEach(usernames::add);

        boolean baseTaken = usernames.stream()
                .anyMatch(username -> username.equals(baseUsername));

        if (!baseTaken) {
            return baseUsername;
        }

        int maxSuffix = getMaxSuffix(usernames, baseUsername);
        return baseUsername + (maxSuffix + 1);
    }

    private int getMaxSuffix(List<String> usernames, String baseUsername) {
        int maxSuffix = 0;

        for (String username : usernames) {
            if (!username.startsWith(baseUsername)) {
                continue;
            }
            String suffix = username.substring(baseUsername.length());
            if (suffix.isEmpty()) {
                continue;
            }
            try {
                int num = Integer.parseInt(suffix);
                if (num > maxSuffix) {
                    maxSuffix = num;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return maxSuffix;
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
