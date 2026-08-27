package com.example.threads.api;

public record CreateTaskRequest(
        @jakarta.validation.constraints.NotBlank(message = "name is required")
        @jakarta.validation.constraints.Size(max = 80, message = "name must have at most 80 characters")
        String name,
        @jakarta.validation.constraints.Min(value = 0, message = "durationMs must be zero or positive")
        @jakarta.validation.constraints.Max(value = 60000, message = "durationMs must be at most 60000")
        long durationMs,
        boolean simulateFailure) {
}
