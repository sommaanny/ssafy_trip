package com.hyetakroute.backend.crawl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@Repository
class BenefitCrawlRunRepository {

    private final JdbcTemplate jdbcTemplate;

    BenefitCrawlRunRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    Optional<Long> findEnabledSourceId(String sourceName) {
        return jdbcTemplate.query("""
                        SELECT id
                        FROM crawl_sources
                        WHERE source_name = ? AND enabled = TRUE
                        ORDER BY id
                        LIMIT 1
                        """,
                (rs, rowNum) -> rs.getLong("id"),
                sourceName
        ).stream().findFirst();
    }

    Long startRun(Long crawlSourceId, String jobName, String triggerType) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO benefit_crawl_runs
                    (crawl_source_id, job_name, trigger_type, status, started_at)
                    VALUES (?, ?, ?, 'RUNNING', ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, crawlSourceId);
            statement.setString(2, jobName);
            statement.setString(3, triggerType);
            statement.setObject(4, LocalDateTime.now());
            return statement;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).longValue();
    }

    void finishRun(Long crawlRunId, int collectedCount, int failedCount) {
        jdbcTemplate.update("""
                        UPDATE benefit_crawl_runs
                        SET status = 'SUCCESS',
                            collected_count = ?,
                            failed_count = ?,
                            finished_at = ?
                        WHERE id = ?
                        """,
                collectedCount,
                failedCount,
                LocalDateTime.now(),
                crawlRunId
        );
    }

    void failRun(Long crawlRunId, int collectedCount, int failedCount, String errorMessage) {
        jdbcTemplate.update("""
                        UPDATE benefit_crawl_runs
                        SET status = 'FAILED',
                            collected_count = ?,
                            failed_count = ?,
                            error_message = ?,
                            finished_at = ?
                        WHERE id = ?
                        """,
                collectedCount,
                failedCount,
                errorMessage,
                LocalDateTime.now(),
                crawlRunId
        );
    }
}
