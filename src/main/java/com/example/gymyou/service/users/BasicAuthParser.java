package com.example.gymyou.service.users;

import com.example.gymyou.exception.AuthenticationException;
import com.example.gymyou.logging.TransactionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

@Component
@Slf4j
public class BasicAuthParser {
    public Credentials parse(String authorizationHeader) {

        if (authorizationHeader == null || !authorizationHeader.startsWith("Basic ")) {
            throw new AuthenticationException("Missing or invalid Authorization header");
        }

        String base64 = authorizationHeader.substring("Basic ".length()).trim();
        String decoded;
        try {
            decoded = new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            log.info("txId={} [BasicAuthParser] Invalid Basic users encoding",
                    TransactionContext.getTransactionId());
            throw new AuthenticationException("Invalid Basic users encoding");
        }

        int colonIndex = decoded.indexOf(':');
        if (colonIndex <= 0) {
            log.info("txId={} [BasicAuthParser] Invalid Basic users format",
                    TransactionContext.getTransactionId());
            throw new AuthenticationException("Invalid Basic users format");
        }

        String username = decoded.substring(0, colonIndex);
        String password = decoded.substring(colonIndex + 1);
        return new Credentials(username, password);
    }

    public void ensureSameUser(String pathUsername, Credentials credentials) {
        if (!Objects.equals(pathUsername, credentials.username())) {
            log.info("txId={} [BasicAuthParser] Cannot operate on another user's profile",
                    TransactionContext.getTransactionId());
            throw new AuthenticationException("Cannot operate on another user's profile");
        }
    }
}
