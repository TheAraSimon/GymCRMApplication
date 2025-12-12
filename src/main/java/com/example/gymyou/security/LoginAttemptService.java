package com.example.gymyou.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 3;
    private static final long BLOCK_DURATION_MS = 300_000;

    private static class AttemptInfo {
        int attempts;
        Instant blockedUntil;
    }

    private final Map<String, AttemptInfo> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String username) {
        AttemptInfo info = attempts.get(username);
        if (info == null || info.blockedUntil == null) {
            return false;
        }
        if (Instant.now().isAfter(info.blockedUntil)) {
            attempts.remove(username);
            return false;
        }
        return true;
    }

    public void loginSucceeded(String username) {
        attempts.remove(username);
    }

    public void loginFailed(String username) {
        AttemptInfo info = attempts.computeIfAbsent(username, u -> new AttemptInfo());
        info.attempts++;
        if (info.attempts >= MAX_ATTEMPTS) {
            info.blockedUntil = Instant.now().plusMillis(BLOCK_DURATION_MS);
        }
    }
}
