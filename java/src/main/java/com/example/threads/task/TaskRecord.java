package com.example.threads.task;

import java.time.Instant;
import java.util.UUID;

public final class TaskRecord {

    private final UUID id;
    private final long sequence;
    private final String name;
    private final long durationMs;
    private boolean simulateFailure;
    private int retryCount;
    private TaskStatus status;
    private Instant queuedAt;
    private Instant startedAt;
    private Instant finishedAt;
    private String error;

    public TaskRecord(UUID id, long sequence, String name, long durationMs, boolean simulateFailure) {
        this.id = id;
        this.sequence = sequence;
        this.name = name;
        this.durationMs = durationMs;
        this.simulateFailure = simulateFailure;
        this.status = TaskStatus.QUEUED;
        this.queuedAt = Instant.now();
    }

    public synchronized void markRunning() {
        status = TaskStatus.RUNNING;
        startedAt = Instant.now();
        error = null;
    }

    public synchronized void markCompleted() {
        status = TaskStatus.COMPLETED;
        finishedAt = Instant.now();
        error = null;
    }

    public synchronized void markFailed(String error) {
        status = TaskStatus.FAILED;
        finishedAt = Instant.now();
        this.error = error;
    }

    public synchronized boolean requeue() {
        if (retryCount >= 1) {
            return false;
        }
        retryCount++;
        status = TaskStatus.QUEUED;
        queuedAt = Instant.now();
        startedAt = null;
        finishedAt = null;
        error = null;
        return true;
    }

    public synchronized TaskSnapshot snapshot() {
        return new TaskSnapshot(id, sequence, name, durationMs, status, queuedAt, startedAt, finishedAt, error, retryCount);
    }

    public synchronized boolean shouldFail() {
        boolean failure = simulateFailure;
        simulateFailure = false;
        return failure;
    }
    
    public UUID id() {
        return id;
    }

    public long sequence() {
        return sequence;
    }

    public long durationMs() {
        return durationMs;
    }
}
