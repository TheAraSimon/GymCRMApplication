package com.example.gymyou.service.users;

import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.repository.UserRepository;
import io.micrometer.core.instrument.Counter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@AllArgsConstructor
@Service
@Slf4j
public class UserAuthenticationService {

    @Qualifier("loginFailureCounter")
    private final Counter loginFailureCounter;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserEntity authenticate(String username, String password) {
        UserEntity userEntity = userRepository.findByUsername(username).
                orElseThrow(() -> {
                    log.info("txId={} [UserAuthenticationService] User not found: {}",
                            TransactionContext.getTransactionId(), username);
                    loginFailureCounter.increment();
                    return new AuthenticationException(String.format("User not found: %s", username));
                });
        if (!Objects.equals(userEntity.getPassword(), password)) {
            log.info("txId={} [UserAuthenticationService] Bad credentials: {}",
                    TransactionContext.getTransactionId(), username);
            loginFailureCounter.increment();
            throw new AuthenticationException("Bad credentials");
        }
        return userEntity;
    }

    @Transactional(readOnly = true)
    public void authenticateUser(String username, String password) {
        authenticate(username, password);
    }
}
