package com.example.threads.task;

import java.time.Instant;
import java.util.UUID;

public record TaskSnapshot(
        UUID id,
        long sequence,
        String name,
        long durationMs,
        TaskStatus status,
        Instant queuedAt,
        Instant startedAt,
        Instant finishedAt,
        String error,
        int retryCount) {
}
