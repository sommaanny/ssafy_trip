package com.hyetakroute.backend.ai;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Objects;

@Repository
class LlmRunRepository {

    private final JdbcTemplate jdbcTemplate;

    LlmRunRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    Long startRun(Long rawDocumentId, String provider, String modelName, String promptVersion, String requestPrompt) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO llm_normalization_runs
                    (raw_document_id, provider, model_name, prompt_version, status, request_prompt, started_at)
                    VALUES (?, ?, ?, ?, 'RUNNING', ?, ?)
                    """, Statement.RETURN_GENERATED_KEYS);
            statement.setLong(1, rawDocumentId);
            statement.setString(2, provider);
            statement.setString(3, modelName);
            statement.setString(4, promptVersion);
            statement.setString(5, requestPrompt);
            statement.setObject(6, LocalDateTime.now());
            return statement;
        }, keyHolder);
        return Objects.requireNonNull(keyHolder.getKey()).longValue();
    }

    void succeed(Long runId, Double confidenceScore, int requestTokens, int responseTokens, String responseText, String normalizedJson) {
        jdbcTemplate.update("""
                        UPDATE llm_normalization_runs
                        SET status = 'SUCCESS',
                            confidence_score = ?,
                            request_tokens = ?,
                            response_tokens = ?,
                            response_text = ?,
                            normalized_json = ?,
                            finished_at = ?
                        WHERE id = ?
                        """,
                confidenceScore,
                requestTokens,
                responseTokens,
                responseText,
                normalizedJson,
                LocalDateTime.now(),
                runId
        );
    }

    void fail(Long runId, String errorMessage, String responseText) {
        jdbcTemplate.update("""
                        UPDATE llm_normalization_runs
                        SET status = 'FAILED',
                            error_message = ?,
                            response_text = ?,
                            finished_at = ?
                        WHERE id = ?
                        """,
                errorMessage,
                responseText,
                LocalDateTime.now(),
                runId
        );
    }
}
