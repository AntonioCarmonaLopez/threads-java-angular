package com.example.threads.task;

import com.example.threads.config.ThreadPoolProperties;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TaskServiceTest {

    private ExecutorService executor;

    @AfterEach
    void closeExecutor() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    @Test
        void runsTasksOnAvailableWorkersAndQueuesExcessTasks() throws Exception {
        executor = Executors.newFixedThreadPool(3);
        TaskService service = new TaskService(executor, new ThreadPoolProperties(3));

        List<TaskSnapshot> queuedTasks = IntStream.range(0, 4)
            .mapToObj(index -> service.enqueue("task-" + index, 250, false))
                .toList();

        awaitRunningTasks(service, queuedTasks.subList(0, 3));
        org.junit.jupiter.api.Assertions.assertEquals(TaskStatus.QUEUED, service.get(queuedTasks.get(3).id()).status());
        org.junit.jupiter.api.Assertions.assertEquals(3, service.getThreadStatus().activeWorkers());
        org.junit.jupiter.api.Assertions.assertEquals(1, service.getThreadStatus().waitingTasks());
        org.junit.jupiter.api.Assertions.assertEquals(List.of("task-0", "task-1", "task-2"),
            service.getThreadStatus().activeTaskNames());

        awaitTerminalStates(service, queuedTasks);
        List<TaskSnapshot> completedTasks = queuedTasks.stream().map(task -> service.get(task.id())).toList();

        org.junit.jupiter.api.Assertions.assertEquals(List.of(0L, 1L, 2L),
            completedTasks.subList(0, 3).stream().map(TaskSnapshot::sequence).toList());
        org.junit.jupiter.api.Assertions.assertTrue(completedTasks.stream()
                .allMatch(task -> task.status() == TaskStatus.COMPLETED));
        org.junit.jupiter.api.Assertions.assertTrue(completedTasks.get(3).startedAt()
            .isAfter(completedTasks.get(0).finishedAt()));
    }

    @Test
    void failureIsRetriedAndDoesNotBlockFollowingTasks() throws Exception {
        executor = Executors.newFixedThreadPool(2);
        TaskService service = new TaskService(executor, new ThreadPoolProperties(2));

        TaskSnapshot failed = service.enqueue("failed", 10, true);
        TaskSnapshot following = service.enqueue("following", 10, false);

        awaitTerminalStates(service, List.of(failed, following));

        org.junit.jupiter.api.Assertions.assertEquals(TaskStatus.COMPLETED, service.get(failed.id()).status());
        org.junit.jupiter.api.Assertions.assertEquals(TaskStatus.COMPLETED, service.get(following.id()).status());
    }

    @Test
    void unknownTaskIsRejected() {
        executor = Executors.newFixedThreadPool(1);
        TaskService service = new TaskService(executor, new ThreadPoolProperties(1));
        UUID unknownId = UUID.randomUUID();

        org.junit.jupiter.api.Assertions.assertThrows(TaskNotFoundException.class, () -> service.get(unknownId));
    }

    @Test
    void returnsAllTasksInCreationOrder() {
        executor = Executors.newFixedThreadPool(1);
        TaskService service = new TaskService(executor, new ThreadPoolProperties(1));

        service.enqueue("first", 100, false);
        service.enqueue("second", 100, false);

        org.junit.jupiter.api.Assertions.assertEquals(List.of(0L, 1L),
                service.getAll().stream().map(TaskSnapshot::sequence).toList());
    }

    @Test
    void clearsAndCancelsAllTasks() throws Exception {
        executor = Executors.newFixedThreadPool(1);
        TaskService service = new TaskService(executor, new ThreadPoolProperties(1));
        TaskSnapshot completed = service.enqueue("completed", 0, false);
        TaskSnapshot waiting = service.enqueue("waiting", 1_000, false);

        awaitTerminalStates(service, List.of(completed));
        service.clearAll();

        org.junit.jupiter.api.Assertions.assertTrue(service.getAll().isEmpty());
        org.junit.jupiter.api.Assertions.assertThrows(TaskNotFoundException.class, () -> service.get(waiting.id()));
    }

    private void awaitTerminalStates(TaskService service, List<TaskSnapshot> tasks) throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < deadline) {
            if (tasks.stream().map(task -> service.get(task.id()).status())
                    .allMatch(status -> status == TaskStatus.COMPLETED || status == TaskStatus.FAILED)) {
                return;
            }
            Thread.sleep(10);
        }
        org.junit.jupiter.api.Assertions.fail("Tasks did not finish before the timeout");
    }

    private void awaitRunningTasks(TaskService service, List<TaskSnapshot> tasks) throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (System.nanoTime() < deadline) {
            if (tasks.stream().map(task -> service.get(task.id()).status())
                    .allMatch(status -> status == TaskStatus.RUNNING)) {
                return;
            }
            Thread.sleep(10);
        }
        org.junit.jupiter.api.Assertions.fail("Tasks did not start before the timeout");
    }
}
