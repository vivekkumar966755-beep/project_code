package com.example.demo.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Map;

/**
 * Native Spring JDBC Data Access Object (DAO) for aggregated platform telemetry.
 * Complements JPA repositories with direct SQL aggregate queries via {@link JdbcTemplate}.
 */
@Repository
@RequiredArgsConstructor
public class QuizStatisticsDao {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Executes a native SQL query to compute platform-wide counts and average score percentage.
     *
     * @return map containing {@code total_users}, {@code published_quizzes},
     *         {@code total_attempts}, and {@code avg_score_pct}
     */
    public Map<String, Object> getAggregatedPlatformMetrics() {
        String sql = """
            SELECT
                (SELECT COUNT(*) FROM users) AS total_users,
                (SELECT COUNT(*) FROM quizzes WHERE status = 'APPROVED') AS published_quizzes,
                (SELECT COUNT(*) FROM results) AS total_attempts,
                (SELECT COALESCE(AVG(score * 1.0 / NULLIF(total_questions, 0)), 0) * 100 FROM results) AS avg_score_pct
            """;
        return jdbcTemplate.queryForMap(sql);
    }
}
