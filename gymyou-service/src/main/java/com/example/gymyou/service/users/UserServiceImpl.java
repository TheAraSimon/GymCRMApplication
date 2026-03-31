package com.example.gymyou.service.users;

import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.exception.UserNotFoundException;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.repository.TraineeRepository;
import com.example.gymyou.repository.TrainerRepository;
import com.example.gymyou.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@AllArgsConstructor
@Slf4j
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final PasswordEncoder passwordEncoder;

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
        return String.format("%s%s", baseUsername, (maxSuffix + 1));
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

    @Override
    public void changePassword(String username, String oldPassword, String newPassword) {
        log.info("txId={} [UserService] Changing password of username {}",
                TransactionContext.getTransactionId(), username);

        UserEntity userEntity = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.info("txId={} [UserService] User not found for changing password: {}",
                            TransactionContext.getTransactionId(), username);
                    return new UserNotFoundException(
                            String.format("User not found for changing password: %s", username));
                });

        if (oldPassword == null || oldPassword.isBlank()
                || !passwordEncoder.matches(oldPassword, userEntity.getPassword())) {
            log.info("txId={} [UserService] Wrong old password for username {}",
                    TransactionContext.getTransactionId(), username);
            throw new AuthenticationException("Old password is incorrect");
        }
        if (newPassword == null || newPassword.isBlank()) {
            log.info("txId={} [UserService] New password must not be blank",
                    TransactionContext.getTransactionId());
            throw new IllegalArgumentException("New password must not be blank");
        }
        if (passwordEncoder.matches(newPassword, userEntity.getPassword())) {
            log.info("txId={} [UserService] New password must be different from old password",
                    TransactionContext.getTransactionId());
            throw new IllegalArgumentException("New password must be different from old password");
        }
        String encoded = passwordEncoder.encode(newPassword);
        userEntity.setPassword(encoded);
        userRepository.save(userEntity);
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
        return String.format("%s%s", Character.toUpperCase(trimmedString.charAt(0)),
                trimmedString.substring(1).toLowerCase());
    }
}
