package com.example.gymyou.service.auth;

import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@AllArgsConstructor
@Service
@Slf4j
public class UserAuthenticationService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserEntity authenticate(String username, String password) {
        UserEntity userEntity = userRepository.findByUsername(username).
                orElseThrow(() -> {
                    log.info("txId={} [UserAuthenticationService] User not found: {}",
                            TransactionContext.getTransactionId(), username);
                    return new AuthenticationException(String.format("User not found: %s", username));
                });
        if (!Objects.equals(userEntity.getPassword(), password)) {
            log.info("txId={} [UserAuthenticationService] Bad credentials: {}",
                    TransactionContext.getTransactionId(), username);
            throw new AuthenticationException("Bad credentials");
        }
        return userEntity;
    }

    @Transactional(readOnly = true)
    public void authenticateUser(String username, String password) {
        authenticate(username, password);
    }

    @Transactional(readOnly = true)
    public void authenticateTrainee(String username, String password) {
        UserEntity userEntity = authenticate(username, password);
        if (!(userEntity instanceof TraineeEntity)) {
            log.info("txId={} [UserAuthenticationService] User is not a trainee: {}",
                    TransactionContext.getTransactionId(), username);
            throw new AuthenticationException("User is not a trainee");
        }
    }

    @Transactional(readOnly = true)
    public void authenticateTrainer(String username, String password) {
        UserEntity userEntity = authenticate(username, password);
        if (!(userEntity instanceof TrainerEntity)) {
            log.info("txId={} [UserAuthenticationService] User is not a trainer: {}",
                    TransactionContext.getTransactionId(), username);
            throw new AuthenticationException("User is not a trainer");
        }
    }
}
