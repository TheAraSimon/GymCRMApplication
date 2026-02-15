package com.example.gymyou.client.trainerworkloadservice;

import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.security.JwtService;
import com.example.gymyou.security.TokenBlacklistService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/auth")
@RequiredArgsConstructor
@Slf4j
public class InternalAuthController {

    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;

    @PostMapping("/validate")
    public ResponseEntity<Void> validateToken(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestHeader(value = TransactionContext.TX_HEADER, required = false) String txId) {
        try {
            String token = jwtService.extractToken(authorizationHeader);
            log.info("txId={} [Introspection] validate called tokenPresent={}", txId, token != null && !token.isBlank());
            if (token == null || token.isBlank() || tokenBlacklistService.isRevoked(token) || !jwtService.isTokenValid(token)) {
                log.info("txId={} [InternalAuthController] Invalid/expired token, so request is unauthorized", txId);
                return ResponseEntity.status((HttpServletResponse.SC_UNAUTHORIZED)).build();
            }
            return ResponseEntity.noContent().build();

        } catch (Exception ex) {
            log.warn("Token validation failed: {}", ex.getMessage());
            return ResponseEntity.status((HttpServletResponse.SC_UNAUTHORIZED)).build();
        }
    }
}
