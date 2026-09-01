package com.example.threads.task;

import java.util.List;

public record ThreadStatusSnapshot(
        int configuredWorkers,
        int activeWorkers,
        int waitingTasks,
        boolean sequentialLockActive,
        String executionStatus,
        List<String> activeTaskNames) {
}
