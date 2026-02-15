package org.example.trainerworkloadservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerworkloadservice.exception.ServiceUnavailableAuthException;
import org.example.trainerworkloadservice.exception.UnauthorizedAuthException;
import org.example.trainerworkloadservice.logging.TransactionContext;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenIntrospectionService {

    private final GymyouTokenValidationClient client;

    @CircuitBreaker(name = "gymyouValidateToken", fallbackMethod = "fallback")
    public void validate() {
        ResponseEntity<Void> responseEntity = client.validateToken();
        int code = responseEntity.getStatusCode().value();
        if ((code >= 200 && code < 300)) {
            return;
        }
        if (code == 401) {
            log.warn("txId={} [TokenIntrospectionService] Request is not authorized",
                    TransactionContext.getTransactionId());
            throw new UnauthorizedAuthException("Unauthorized");
        }
        log.warn("txId={} [TokenIntrospectionService] Auth service unavailable, status: {}",
                TransactionContext.getTransactionId(), code);
        throw new ServiceUnavailableAuthException("TokenIntrospectionService service is unavailable");
    }

    public void fallback(Throwable t) {
        log.warn("txId={} [TokenIntrospectionService] Introspection failed: {}",
                TransactionContext.getTransactionId(), t == null ? "unknown error" : t.toString());
        throw new ServiceUnavailableAuthException("TokenIntrospectionService service is unavailable");
    }
}
