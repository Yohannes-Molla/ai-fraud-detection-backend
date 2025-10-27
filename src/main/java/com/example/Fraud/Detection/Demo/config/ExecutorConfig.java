package com.example.Fraud.Detection.Demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ExecutorConfig {

    @Bean
    public ExecutorService executorService() {
        // Use a fixed thread pool for better concurrency control
        return Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
    }
}
