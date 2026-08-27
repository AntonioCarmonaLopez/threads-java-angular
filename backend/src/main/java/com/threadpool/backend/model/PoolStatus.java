package com.threadpool.backend.model;

public class PoolStatus {
    private final int poolSize;
    private final int activeWorkers;
    private final int queueSize;
    private final java.util.List<Job> jobs;

    public PoolStatus(int poolSize, int activeWorkers, int queueSize, java.util.List<Job> jobs) {
        this.poolSize = poolSize;
        this.activeWorkers = activeWorkers;
        this.queueSize = queueSize;
        this.jobs = jobs;
    }

    public int getPoolSize() { return poolSize; }
    public int getActiveWorkers() { return activeWorkers; }
    public int getQueueSize() { return queueSize; }
    public java.util.List<Job> getJobs() { return jobs; }
}
