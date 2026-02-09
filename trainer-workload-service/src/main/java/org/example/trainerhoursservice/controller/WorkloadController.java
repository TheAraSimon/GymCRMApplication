package org.example.trainerhoursservice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.trainerhoursservice.dto.MonthlyWorkloadResponse;
import org.example.trainerhoursservice.dto.WorkloadEventRequest;
import org.example.trainerhoursservice.service.WorkloadService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workload")
@RequiredArgsConstructor
@Slf4j
public class WorkloadController {
    private final WorkloadService workloadService;

    @PostMapping("/events")
    public ResponseEntity<Void> accept(@RequestBody WorkloadEventRequest request) {
        workloadService.applyEvent(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/summary/{username}")
    public ResponseEntity<MonthlyWorkloadResponse> summary(@PathVariable String username) {
        return ResponseEntity.ok(workloadService.getTrainerMonthlySummary(username));
    }
}
