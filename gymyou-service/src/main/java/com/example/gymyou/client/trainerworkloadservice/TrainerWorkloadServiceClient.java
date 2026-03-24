package com.example.gymyou.client.trainerworkloadservice;

import com.example.gymyou.client.trainerworkloadservice.dto.MonthlyWorkloadResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "trainer-workload-service", configuration = FeignForwardAuthConfig.class)
public interface TrainerWorkloadServiceClient {

    @GetMapping("/api/workload/summary/{username}")
    MonthlyWorkloadResponse getSummary(@PathVariable String username);
}
