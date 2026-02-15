package com.example.gymyou.client.trainerworkloadservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "trainer-workload-service", configuration = FeignForwardAuthConfig.class)
public interface TrainerWorkloadServiceClient {

    @PostMapping("/api/workload/events")
    void sendEvent(@RequestBody WorkloadEventRequest request);
}
