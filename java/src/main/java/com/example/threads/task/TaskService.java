package com.example.threads.task;

import com.example.threads.config.ThreadPoolProperties;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

@org.springframework.stereotype.Service
public class TaskService {

    private final ExecutorService executor;
    private final ThreadPoolProperties threadPoolProperties;
    private final AtomicLong sequenceGenerator = new AtomicLong();
    private final Map<UUID, TaskRecord> tasks = new ConcurrentHashMap<>();
    private final Map<UUID, Future<?>> taskFutures = new ConcurrentHashMap<>();

    public TaskService(ExecutorService executor, ThreadPoolProperties threadPoolProperties) {
        this.executor = executor;
        this.threadPoolProperties = threadPoolProperties;
    }

    public TaskSnapshot enqueue(String name, long durationMs, boolean simulateFailure) {
        UUID id = UUID.randomUUID();
        long sequence = sequenceGenerator.getAndIncrement();
        TaskRecord task = new TaskRecord(id, sequence, name, durationMs, simulateFailure);
        tasks.put(id, task);
        taskFutures.put(id, executor.submit(() -> execute(task)));
        return task.snapshot();
    }

    public TaskSnapshot get(UUID id) {
        TaskRecord task = tasks.get(id);
        if (task == null) {
            throw new TaskNotFoundException(id);
        }
        return task.snapshot();
    }

    public List<TaskSnapshot> getAll() {
        return tasks.values().stream()
            .map(TaskRecord::snapshot)
            .sorted(Comparator.comparingLong(TaskSnapshot::sequence))
            .toList();
    }

    public void clearAll() {
        taskFutures.values().forEach(taskFuture -> taskFuture.cancel(true));
        taskFutures.clear();
        tasks.clear();
    }

    public ThreadStatusSnapshot getThreadStatus() {
        List<TaskSnapshot> runningTasks = tasks.values().stream()
            .map(TaskRecord::snapshot)
            .filter(task -> task.status() == TaskStatus.RUNNING)
            .sorted(Comparator.comparingLong(TaskSnapshot::sequence))
            .toList();
        int waitingTasks = (int) tasks.values().stream()
            .map(TaskRecord::snapshot)
            .filter(task -> task.status() == TaskStatus.QUEUED)
            .count();
        return new ThreadStatusSnapshot(
            threadPoolProperties.count(),
            runningTasks.size(),
            waitingTasks,
            false,
            !runningTasks.isEmpty() ? "RUNNING" : waitingTasks > 0 ? "WAITING" : "IDLE",
            runningTasks.stream().map(TaskSnapshot::name).toList());
    }

    private void execute(TaskRecord task) {
        task.markRunning();
        try {
            Thread.sleep(task.durationMs());
            if (task.shouldFail()) {
                throw new IllegalStateException("Simulated task failure");
            }
            task.markCompleted();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            task.markFailed("Task interrupted");
        } catch (RuntimeException exception) {
            if (task.requeue()) {
                taskFutures.put(task.id(), executor.submit(() -> execute(task)));
            } else {
                task.markFailed(exception.getMessage());
            }
        }
    }
}
