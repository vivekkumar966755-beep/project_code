package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configures Spring's asynchronous task execution infrastructure for background
 * analytics processing without blocking HTTP request threads.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Defines a bounded worker thread pool named {@code quizTaskExecutor}.
     *
     * @return configured {@link Executor} bean for {@code @Async} service methods
     */
    @Bean(name = "quizTaskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("QuizAsyncWorker-");
        executor.initialize();
        return executor;
    }
}
