package com.threadpool.backend.model;

public class Job {
    private final String id;
    private final String name;
    private final int durationSeconds;
    private volatile JobStatus status;
    private volatile int workerId;

    public Job(String id, String name, int durationSeconds) {
        this.id = id;
        this.name = name;
        this.durationSeconds = durationSeconds;
        this.status = JobStatus.QUEUED;
        this.workerId = -1;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getDurationSeconds() { return durationSeconds; }
    public JobStatus getStatus() { return status; }
    public int getWorkerId() { return workerId; }

    public void setStatus(JobStatus status) { this.status = status; }
    public void setWorkerId(int workerId) { this.workerId = workerId; }
}
