package com.threadpool.backend;

import com.threadpool.backend.model.Job;
import com.threadpool.backend.model.JobStatus;
import com.threadpool.backend.model.PoolStatus;
import com.threadpool.backend.service.ThreadPoolService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class ThreadPoolServiceTest {

    private ThreadPoolService service;

    @BeforeEach
    void setUp() {
        SimpMessagingTemplate template = Mockito.mock(SimpMessagingTemplate.class);
        service = new ThreadPoolService(template);
    }

    @Test
    void jobIsInitiallyQueued() {
        Job job = service.submitJob("TestJob", 60);
        assertThat(job.getName()).isEqualTo("TestJob");
        // With pool size 3 and only 1 job submitted, it should be running immediately
        assertThat(job.getStatus()).isIn(JobStatus.RUNNING, JobStatus.QUEUED);
    }

    @Test
    void poolSizeIsThree() {
        PoolStatus status = service.getStatus();
        assertThat(status.getPoolSize()).isEqualTo(3);
    }

    @Test
    void fourthJobIsQueued() throws InterruptedException {
        // Submit 4 long-running jobs; the 4th should be QUEUED
        Job j1 = service.submitJob("Job1", 60);
        Job j2 = service.submitJob("Job2", 60);
        Job j3 = service.submitJob("Job3", 60);
        Job j4 = service.submitJob("Job4", 60);

        Thread.sleep(200); // give dispatcher time

        assertThat(j1.getStatus()).isEqualTo(JobStatus.RUNNING);
        assertThat(j2.getStatus()).isEqualTo(JobStatus.RUNNING);
        assertThat(j3.getStatus()).isEqualTo(JobStatus.RUNNING);
        assertThat(j4.getStatus()).isEqualTo(JobStatus.QUEUED);

        PoolStatus status = service.getStatus();
        assertThat(status.getQueueSize()).isEqualTo(1);
        assertThat(status.getActiveWorkers()).isEqualTo(3);
    }

    @Test
    void queuedJobRunsAfterWorkerFrees() throws InterruptedException {
        service.submitJob("Job1", 1); // completes in 1s
        service.submitJob("Job2", 60);
        service.submitJob("Job3", 60);
        service.submitJob("Job4", 60); // queued

        // Wait for job1 to complete
        TimeUnit.SECONDS.sleep(2);

        PoolStatus status = service.getStatus();
        // Queue should now be empty as job4 took the freed slot
        assertThat(status.getQueueSize()).isEqualTo(0);
    }

    @Test
    void resetClearsAllJobs() {
        service.submitJob("Job1", 60);
        service.reset();
        PoolStatus status = service.getStatus();
        assertThat(status.getJobs()).isEmpty();
        assertThat(status.getQueueSize()).isEqualTo(0);
    }
}
