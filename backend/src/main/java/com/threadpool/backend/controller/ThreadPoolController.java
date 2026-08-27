package com.threadpool.backend.controller;

import com.threadpool.backend.model.Job;
import com.threadpool.backend.model.PoolStatus;
import com.threadpool.backend.service.ThreadPoolService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ThreadPoolController {

    private final ThreadPoolService threadPoolService;

    public ThreadPoolController(ThreadPoolService threadPoolService) {
        this.threadPoolService = threadPoolService;
    }

    @PostMapping("/jobs")
    public ResponseEntity<Job> submitJob(@RequestBody Map<String, Object> body) {
        String name = (String) body.getOrDefault("name", "Job");
        int duration = (int) body.getOrDefault("duration", 3);
        Job job = threadPoolService.submitJob(name, duration);
        return ResponseEntity.ok(job);
    }

    @GetMapping("/status")
    public ResponseEntity<PoolStatus> getStatus() {
        return ResponseEntity.ok(threadPoolService.getStatus());
    }

    @DeleteMapping("/jobs")
    public ResponseEntity<Void> reset() {
        threadPoolService.reset();
        return ResponseEntity.ok().build();
    }
}
