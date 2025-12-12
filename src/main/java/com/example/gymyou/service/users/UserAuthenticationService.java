package com.example.gymyou.service.users;

import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.metrics.GymyouMetrics;
import com.example.gymyou.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
@Service
@Slf4j
public class UserAuthenticationService {

    private final GymyouMetrics metrics;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserEntity authenticate(String username, String rawPassword) {
        UserEntity userEntity = userRepository.findByUsername(username).
                orElseThrow(() -> {
                    log.info("txId={} [UserAuthenticationService] User not found: {}",
                            TransactionContext.getTransactionId(), username);
                    metrics.incrementLoginFailure();
                    return new AuthenticationException(String.format("User not found: %s", username));
                });
        if (!passwordEncoder.matches(rawPassword, userEntity.getPassword())) {
            log.info("txId={} [UserAuthenticationService] Bad credentials: {}",
                    TransactionContext.getTransactionId(), username);
            metrics.incrementLoginFailure();
            throw new AuthenticationException("Bad credentials");
        }
        return userEntity;
    }

    @Transactional(readOnly = true)
    public void authenticateUser(String username, String password) {
        authenticate(username, password);
    }
}
