package com.example.threads.task;

public record ThreadStatusSnapshot(
        int configuredWorkers,
        int activeWorkers,
        int waitingTasks,
        boolean sequentialLockActive,
        String executionStatus) {
}
