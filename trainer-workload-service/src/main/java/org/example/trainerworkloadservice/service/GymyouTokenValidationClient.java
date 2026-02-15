package org.example.trainerworkloadservice.service;

import org.example.trainerworkloadservice.config.FeignForwardAuthConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "gymyou-service", configuration = FeignForwardAuthConfig.class)
public interface GymyouTokenValidationClient {
    @PostMapping("/internal/auth/validate")
    ResponseEntity<Void> validateToken();
}