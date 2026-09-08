package com.example.threads.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;


@org.springframework.context.annotation.Configuration
public class ThreadPoolConfig {

    @Bean(destroyMethod = "shutdown")
    ExecutorService taskExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}
