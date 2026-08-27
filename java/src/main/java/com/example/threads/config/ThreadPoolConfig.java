package com.example.threads.config;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.context.annotation.Bean;


@org.springframework.context.annotation.Configuration
@org.springframework.boot.context.properties.EnableConfigurationProperties(ThreadPoolProperties.class)
public class ThreadPoolConfig {

    @Bean(destroyMethod = "shutdown")
    ExecutorService taskExecutor(ThreadPoolProperties properties) {
        return Executors.newFixedThreadPool(properties.count(), Thread.ofPlatform().factory());
    }
}
