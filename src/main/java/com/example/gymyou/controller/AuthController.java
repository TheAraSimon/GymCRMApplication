package com.example.gymyou.controller;

import com.example.gymyou.dto.auth.ChangePasswordRequest;
import com.example.gymyou.dto.auth.LoginRequest;
import com.example.gymyou.dto.auth.LoginResponse;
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
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest loginRequest
    ) {
        String token = userAuthenticationService.login(loginRequest.getUsername(), loginRequest.getPassword());
        log.info("txId={} [AuthController] Login by username: {}",
                TransactionContext.getTransactionId(), loginRequest.getUsername());
        return ResponseEntity.ok(new LoginResponse(token));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> logout(String jwtToken) {
        userAuthenticationService.logout(jwtToken);
        log.info("txId={} [AuthController] Logout",
                TransactionContext.getTransactionId());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/change-password")
    @Operation(summary = "Change password for currently authenticated user")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest) {
        log.info("txId={} [AuthController] Change password for currently authenticated user: {}",
                TransactionContext.getTransactionId(), changePasswordRequest.getUsername());
        userService.changePassword(changePasswordRequest.getUsername(), changePasswordRequest.getNewPassword());
        return ResponseEntity.ok().build();
    }
}
