package com.hyetakroute.backend.admin;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
class AdminBatchRepository {

    private final JdbcClient jdbcClient;

    AdminBatchRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    AdminBatchOverview overview(int limit) {
        List<AdminBatchOverview.JobExecutionSummary> executions = jobExecutions(limit).stream()
                .map(execution -> new AdminBatchOverview.JobExecutionSummary(
                        execution.jobExecutionId(),
                        execution.jobName(),
                        execution.status(),
                        execution.exitCode(),
                        execution.createTime(),
                        execution.startTime(),
                        execution.endTime(),
                        execution.lastUpdated(),
                        stepExecutions(execution.jobExecutionId())
                ))
                .toList();

        return new AdminBatchOverview(
                executions,
                rawDocumentStatuses(),
                llmRunStatuses(),
                recentRawDocuments(),
                count("raw_benefit_documents"),
                count("llm_normalization_runs"),
                count("places"),
                count("benefits")
        );
    }

    private List<JobExecutionRow> jobExecutions(int limit) {
        return jdbcClient.sql("""
                        SELECT e.JOB_EXECUTION_ID, i.JOB_NAME, e.STATUS, e.EXIT_CODE,
                               e.CREATE_TIME, e.START_TIME, e.END_TIME, e.LAST_UPDATED
                        FROM BATCH_JOB_EXECUTION e
                        JOIN BATCH_JOB_INSTANCE i ON i.JOB_INSTANCE_ID = e.JOB_INSTANCE_ID
                        ORDER BY e.CREATE_TIME DESC, e.JOB_EXECUTION_ID DESC
                        LIMIT :limit
                        """)
                .param("limit", limit)
                .query((rs, rowNum) -> new JobExecutionRow(
                        rs.getLong("JOB_EXECUTION_ID"),
                        rs.getString("JOB_NAME"),
                        rs.getString("STATUS"),
                        rs.getString("EXIT_CODE"),
                        rs.getObject("CREATE_TIME", LocalDateTime.class),
                        rs.getObject("START_TIME", LocalDateTime.class),
                        rs.getObject("END_TIME", LocalDateTime.class),
                        rs.getObject("LAST_UPDATED", LocalDateTime.class)
                ))
                .list();
    }

    private List<AdminBatchOverview.StepExecutionSummary> stepExecutions(Long jobExecutionId) {
        return jdbcClient.sql("""
                        SELECT STEP_EXECUTION_ID, STEP_NAME, STATUS, READ_COUNT, WRITE_COUNT,
                               FILTER_COUNT, WRITE_SKIP_COUNT, PROCESS_SKIP_COUNT,
                               START_TIME, END_TIME, EXIT_CODE
                        FROM BATCH_STEP_EXECUTION
                        WHERE JOB_EXECUTION_ID = :jobExecutionId
                        ORDER BY STEP_EXECUTION_ID
                        """)
                .param("jobExecutionId", jobExecutionId)
                .query((rs, rowNum) -> new AdminBatchOverview.StepExecutionSummary(
                        rs.getLong("STEP_EXECUTION_ID"),
                        rs.getString("STEP_NAME"),
                        rs.getString("STATUS"),
                        rs.getLong("READ_COUNT"),
                        rs.getLong("WRITE_COUNT"),
                        rs.getLong("FILTER_COUNT"),
                        rs.getLong("WRITE_SKIP_COUNT"),
                        rs.getLong("PROCESS_SKIP_COUNT"),
                        rs.getObject("START_TIME", LocalDateTime.class),
                        rs.getObject("END_TIME", LocalDateTime.class),
                        rs.getString("EXIT_CODE")
                ))
                .list();
    }

    private List<AdminBatchOverview.RawDocumentStatusSummary> rawDocumentStatuses() {
        return jdbcClient.sql("""
                        SELECT normalized_status, validation_status, COUNT(*) AS count
                        FROM raw_benefit_documents
                        GROUP BY normalized_status, validation_status
                        ORDER BY normalized_status, validation_status
                        """)
                .query((rs, rowNum) -> new AdminBatchOverview.RawDocumentStatusSummary(
                        rs.getString("normalized_status"),
                        rs.getString("validation_status"),
                        rs.getLong("count")
                ))
                .list();
    }

    private List<AdminBatchOverview.LlmRunStatusSummary> llmRunStatuses() {
        return jdbcClient.sql("""
                        SELECT status, COUNT(*) AS count
                        FROM llm_normalization_runs
                        GROUP BY status
                        ORDER BY status
                        """)
                .query((rs, rowNum) -> new AdminBatchOverview.LlmRunStatusSummary(
                        rs.getString("status"),
                        rs.getLong("count")
                ))
                .list();
    }

    private List<AdminBatchOverview.RecentRawDocument> recentRawDocuments() {
        return jdbcClient.sql("""
                        SELECT id, title, normalized_status, validation_status,
                               normalized_benefit_id, matched_place_id, error_message, collected_at
                        FROM raw_benefit_documents
                        ORDER BY id DESC
                        LIMIT 12
                        """)
                .query((rs, rowNum) -> new AdminBatchOverview.RecentRawDocument(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("normalized_status"),
                        rs.getString("validation_status"),
                        nullableLong(rs.getObject("normalized_benefit_id")),
                        nullableLong(rs.getObject("matched_place_id")),
                        rs.getString("error_message"),
                        rs.getObject("collected_at", LocalDateTime.class)
                ))
                .list();
    }

    private long count(String tableName) {
        return jdbcClient.sql("SELECT COUNT(*) FROM " + tableName)
                .query(Long.class)
                .single();
    }

    private Long nullableLong(Object value) {
        return value == null ? null : ((Number) value).longValue();
    }

    private record JobExecutionRow(
            Long jobExecutionId,
            String jobName,
            String status,
            String exitCode,
            LocalDateTime createTime,
            LocalDateTime startTime,
            LocalDateTime endTime,
            LocalDateTime lastUpdated
    ) {
    }
}
