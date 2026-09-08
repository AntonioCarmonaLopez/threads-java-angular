package com.example.threads.task;

import java.util.List;

public record ThreadStatusSnapshot(
        int activeVirtualThreads,
        int waitingTasks,
        String executionStatus,
        List<String> activeTaskNames) {
}
