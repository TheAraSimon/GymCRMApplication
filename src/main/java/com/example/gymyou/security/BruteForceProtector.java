package com.example.gymyou.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BruteForceProtector {

    private static final int MAX_ATTEMPTS = 3;
    private static final Duration LOCK_TIME = Duration.ofMinutes(5);

    private final ConcurrentHashMap<String, AttemptInfo> attempts = new ConcurrentHashMap<>();

    public boolean isLocked(String username) {
        AttemptInfo attemptInfo = attempts.get(username);
        if (attemptInfo == null) {
            return false;
        }

        Instant lockedUntil = attemptInfo.lockedUntil;
        if (lockedUntil == null) {
            return false;
        }

        if (lockedUntil.isAfter(Instant.now())) {
            return true;
        }

        attempts.remove(username);
        return false;
    }

    public void onSuccess(String username) {
        attempts.remove(username);
    }

    public void onFailure(String username) {
        attempts.compute(username, (user, attemptInfo) -> {
            Instant now = Instant.now();
            if (attemptInfo == null) {
                attemptInfo = new AttemptInfo(0, null);
            }

            if (attemptInfo.lockedUntil != null && !attemptInfo.lockedUntil.isAfter(now)) {
                attemptInfo = new AttemptInfo(0, null);
            }

            int failed = attemptInfo.failed + 1;

            if (failed >= MAX_ATTEMPTS) {
                return new AttemptInfo(0, now.plus(LOCK_TIME));
            }

            return new AttemptInfo(failed, null);
        });
    }

    public Instant lockedUntil(String username) {
        AttemptInfo attemptInfo = attempts.get(username);
        return attemptInfo == null ? null : attemptInfo.lockedUntil;
    }

    private record AttemptInfo(int failed, Instant lockedUntil) {
    }
}
