package com.example.gymyou.controller;

import com.example.gymyou.dto.auth.ChangePasswordRequest;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.service.users.BasicAuthParser;
import com.example.gymyou.service.users.Credentials;
import com.example.gymyou.service.users.UserAuthenticationService;
import com.example.gymyou.service.users.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Tag(name = "Authentication & Registration")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final BasicAuthParser basicAuthParser;
    private final UserAuthenticationService userAuthenticationService;
    private final UserService userService;

    @GetMapping("/login")
    @Operation(summary = "Login using Basic Authorization header")
    public ResponseEntity<Void> login(
            @RequestHeader("Authorization") String authorization
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        log.info("txId={} [AuthController] Login: {}",
                TransactionContext.getTransactionId(), credentials.username());
        userAuthenticationService.authenticateUser(credentials.username(), credentials.password());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/change-password")
    @Operation(summary = "Change password for currently authenticated user")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest) {
        log.info("txId={} [AuthController] Change password for currently authenticated user: {}",
                TransactionContext.getTransactionId(), changePasswordRequest.getUsername());
        userService.changePassword(changePasswordRequest.getUsername(), changePasswordRequest.getNewPassword());
        return ResponseEntity.ok().build();
    }
}
