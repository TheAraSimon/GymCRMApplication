package com.example.gymyou.controller;

import com.example.gymyou.dto.auth.ChangePasswordRequest;
import com.example.gymyou.dto.auth.LoginRequest;
import com.example.gymyou.logging.TransactionContext;
import com.example.gymyou.service.users.UserAuthenticationService;
import com.example.gymyou.service.users.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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

    private final UserAuthenticationService userAuthenticationService;
    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "Login")
    public ResponseEntity<Void> login(@RequestBody LoginRequest loginRequest) {
        String token = userAuthenticationService.login(loginRequest.getUsername(), loginRequest.getPassword());
        log.info("txId={} [AuthController] Login by username: {}",
                TransactionContext.getTransactionId(), loginRequest.getUsername());
        return ResponseEntity.ok()
                .header("Authorization", String.format("Bearer %s", token))
                .build();
    }

    @PutMapping("/change-password")
    @Operation(summary = "Change password")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest) {
        log.info("txId={} [AuthController] Change password for currently authenticated user: {}",
                TransactionContext.getTransactionId(), changePasswordRequest.getUsername());
        userService.changePassword(changePasswordRequest.getUsername(),
                changePasswordRequest.getOldPassword(),
                changePasswordRequest.getNewPassword());
        return ResponseEntity.ok().build();
    }
}
