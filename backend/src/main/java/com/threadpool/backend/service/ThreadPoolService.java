package com.threadpool.backend.service;

import com.threadpool.backend.model.Job;
import com.threadpool.backend.model.JobStatus;
import com.threadpool.backend.model.PoolStatus;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ThreadPoolService {

    private static final int POOL_SIZE = 3;

    private final SimpMessagingTemplate messagingTemplate;
    private Semaphore workerSlots = new Semaphore(POOL_SIZE);
    private final boolean[] workerBusy = new boolean[POOL_SIZE];
    private final Queue<Job> waitingQueue = new LinkedList<>();
    private final List<Job> allJobs = new ArrayList<>();
    private final List<Future<?>> inFlightFutures = new ArrayList<>();
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final AtomicInteger jobCounter = new AtomicInteger(0);

    public ThreadPoolService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public synchronized Job submitJob(String name, int durationSeconds) {
        String id = "job-" + jobCounter.incrementAndGet();
        Job job = new Job(id, name, durationSeconds);
        allJobs.add(job);
        waitingQueue.add(job);
        broadcast();
        tryDispatch();
        return job;
    }

    private void tryDispatch() {
        while (!waitingQueue.isEmpty() && workerSlots.tryAcquire()) {
            Job job = waitingQueue.poll();
            int slot = acquireWorkerSlot();
            job.setWorkerId(slot);
            job.setStatus(JobStatus.RUNNING);
            broadcast();
            Future<?> future = executor.submit(() -> executeJob(job, slot));
            inFlightFutures.add(future);
        }
    }

    private void executeJob(Job job, int slot) {
        try {
            Thread.sleep(job.getDurationSeconds() * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        } finally {
            synchronized (this) {
                job.setStatus(JobStatus.COMPLETED);
                releaseWorkerSlot(slot);
                workerSlots.release();
                broadcast();
                tryDispatch();
            }
        }
    }

    private synchronized int acquireWorkerSlot() {
        for (int i = 0; i < POOL_SIZE; i++) {
            if (!workerBusy[i]) {
                workerBusy[i] = true;
                return i;
            }
        }
        return -1;
    }

    private synchronized void releaseWorkerSlot(int slot) {
        if (slot >= 0 && slot < POOL_SIZE) {
            workerBusy[slot] = false;
        }
    }

    public synchronized PoolStatus getStatus() {
        long active = allJobs.stream().filter(j -> j.getStatus() == JobStatus.RUNNING).count();
        return new PoolStatus(POOL_SIZE, (int) active, waitingQueue.size(), new ArrayList<>(allJobs));
    }

    public synchronized void reset() {
        // Cancel all in-flight workers so they don't corrupt state after reset
        for (Future<?> f : inFlightFutures) {
            f.cancel(true);
        }
        inFlightFutures.clear();
        waitingQueue.clear();
        allJobs.clear();
        Arrays.fill(workerBusy, false);
        // Recreate semaphore to restore exactly POOL_SIZE permits
        workerSlots = new Semaphore(POOL_SIZE);
        broadcast();
    }

    private void broadcast() {
        PoolStatus status = getStatus();
        messagingTemplate.convertAndSend("/topic/pool-status", status);
    }
}
