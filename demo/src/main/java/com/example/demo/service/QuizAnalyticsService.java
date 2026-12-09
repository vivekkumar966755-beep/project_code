package com.example.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Handles asynchronous post-submission analytics calculation using a dedicated
 * {@code quizTaskExecutor} worker thread pool.
 */
@Service
@Slf4j
public class QuizAnalyticsService {

    /**
     * Records attempt performance telemetry asynchronously on a background thread.
     *
     * @param quizId        identifier of the attempted quiz
     * @param participantId identifier of the submitting participant
     * @param score         number of correct answers
     * @param total         total number of questions evaluated
     * @return completed future representing asynchronous completion
     */
    @Async("quizTaskExecutor")
    public CompletableFuture<Void> recordAttemptAnalytics(Long quizId, Long participantId, int score, int total) {
        try {
            String threadName = Thread.currentThread().getName();
            double accuracyPct = total > 0 ? (score * 100.0 / total) : 0.0;
            log.info("[Thread: {}] Analytics recorded — Quiz ID: {}, Participant ID: {}, Score: {}/{} ({}%)",
                    threadName, quizId, participantId, score, total, String.format("%.1f", accuracyPct));
            // Simulate background aggregation latency
            Thread.sleep(50);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.warn("Analytics computation thread was interrupted", ex);
        }
        return CompletableFuture.completedFuture(null);
    }
}
