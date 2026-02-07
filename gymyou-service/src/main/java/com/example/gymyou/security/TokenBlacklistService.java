package com.example.gymyou.security;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TokenBlacklistService {

    private final ConcurrentHashMap<String, Instant> revoked = new ConcurrentHashMap<>();

    public void revoke(String token, Instant expiresAt) {
        if (token == null || token.isBlank()) {
            return;
        }
        revoked.put(token, Objects.requireNonNullElse(expiresAt, Instant.MAX));
    }

    public boolean isRevoked(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        Instant exp = revoked.get(token);
        if (exp == null) {
            return false;
        }

        if (exp.isBefore(Instant.now())) {
            revoked.remove(token, exp);
            return false;
        }
        return true;
    }
}
