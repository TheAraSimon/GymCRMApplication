package com.example.gymyou.controller;

import com.example.gymyou.dto.auth.ChangePasswordRequest;
import com.example.gymyou.entity.TraineeEntity;
import com.example.gymyou.entity.TrainerEntity;
import com.example.gymyou.entity.UserEntity;
import com.example.gymyou.service.auth.BasicAuthParser;
import com.example.gymyou.service.auth.Credentials;
import com.example.gymyou.service.auth.UserAuthenticationService;
import com.example.gymyou.service.trainee.TraineeService;
import com.example.gymyou.service.trainer.TrainerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Api(tags = "Authentication & Registration")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final BasicAuthParser basicAuthParser;
    private final UserAuthenticationService userAuthenticationService;
    private final TraineeService traineeService;
    private final TrainerService trainerService;

    @GetMapping("/login")
    @ApiOperation("Login using Basic Authorization header")
    public ResponseEntity<Void> login(
            @RequestHeader("Authorization") String authorization
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        userAuthenticationService.authenticateUser(credentials.username(), credentials.password());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/change-password")
    @ApiOperation("Change password for currently authenticated user")
    public ResponseEntity<Void> changePassword(
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ChangePasswordRequest changePasswordRequest
    ) {
        Credentials credentials = basicAuthParser.parse(authorization);
        UserEntity userEntity = userAuthenticationService.authenticate(credentials.username(), credentials.password());

        if (userEntity instanceof TraineeEntity) {
            traineeService.changePassword(credentials.username(), credentials.password(), changePasswordRequest.getNewPassword());
        } else if (userEntity instanceof TrainerEntity) {
            trainerService.changePassword(credentials.username(), credentials.password(), changePasswordRequest.getNewPassword());
        } else {
            log.info("Authenticated user {} is neither trainee nor trainer", credentials.username());
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .build();
        }

        return ResponseEntity.ok().build();
    }
}
