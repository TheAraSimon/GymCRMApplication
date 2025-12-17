package com.example.gymyou.service.users;

import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.security.BruteForceProtector;
import com.example.gymyou.security.JwtService;
import com.example.gymyou.security.TokenBlacklistService;
import io.micrometer.core.instrument.Counter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@Slf4j
public class UserAuthenticationService {

    @Qualifier("loginFailureCounter")
    private final Counter loginFailureCounter;
    private final AuthenticationManager authenticationManager;
    private final BruteForceProtector bruteForceProtector;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;

    public UserAuthenticationService(
            @Qualifier("loginFailureCounter") Counter loginFailureCounter,
            AuthenticationManager authenticationManager,
            BruteForceProtector bruteForceProtector,
            JwtService jwtService,
            TokenBlacklistService tokenBlacklistService
    ) {
        this.loginFailureCounter = loginFailureCounter;
        this.authenticationManager = authenticationManager;
        this.bruteForceProtector = bruteForceProtector;
        this.jwtService = jwtService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Transactional
    public String login(String username, String rawPassword) {
        if (bruteForceProtector.isLocked(username)) {
            Instant until = bruteForceProtector.lockedUntil(username);
            log.info("txId={} [UserAuthenticationService] User {} locked until {}",
                    TransactionContext.getTransactionId(), username, until);
            throw new AuthenticationException("User is locked. Try again later.");
        }

        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, rawPassword));
            bruteForceProtector.onSuccess(username);
            return jwtService.generateToken(username);
        } catch (org.springframework.security.core.AuthenticationException ex) {
            loginFailureCounter.increment();
            bruteForceProtector.onFailure(username);
            log.info("txId={} [UserAuthenticationService] Login failed for {}",
                    TransactionContext.getTransactionId(), username);
            if (bruteForceProtector.isLocked(username)) {
                log.info("txId={} [UserAuthenticationService] User {} is locked until {}",
                        TransactionContext.getTransactionId(), username, bruteForceProtector.lockedUntil(username));
                throw new AuthenticationException("User is locked. Try again later.");
            }
            throw new AuthenticationException("Bad credentials");
        }
    }

    public void logout(String authorizationHeader) {
        Optional.ofNullable(jwtService.extractToken(authorizationHeader))
                .ifPresent(token -> tokenBlacklistService.revoke(
                        token,
                        jwtService.extractExpiration(token)
                ));
    }
}
