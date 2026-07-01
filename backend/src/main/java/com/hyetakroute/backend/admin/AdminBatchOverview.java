package com.hyetakroute.backend.admin;

import java.time.LocalDateTime;
import java.util.List;

public record AdminBatchOverview(
        List<JobExecutionSummary> executions,
        List<RawDocumentStatusSummary> rawDocumentStatuses,
        List<LlmRunStatusSummary> llmRunStatuses,
        List<RecentRawDocument> recentRawDocuments,
        long rawDocumentCount,
        long llmRunCount,
        long placeCount,
        long benefitCount
) {

    public record JobExecutionSummary(
            Long jobExecutionId,
            String jobName,
            String status,
            String exitCode,
            LocalDateTime createTime,
            LocalDateTime startTime,
            LocalDateTime endTime,
            LocalDateTime lastUpdated,
            List<StepExecutionSummary> steps
    ) {
    }

    public record StepExecutionSummary(
            Long stepExecutionId,
            String stepName,
            String status,
            long readCount,
            long writeCount,
            long filterCount,
            long writeSkipCount,
            long processSkipCount,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String exitCode
    ) {
    }

    public record RawDocumentStatusSummary(
            String normalizedStatus,
            String validationStatus,
            long count
    ) {
    }

    public record LlmRunStatusSummary(
            String status,
            long count
    ) {
    }

    public record RecentRawDocument(
            Long id,
            String title,
            String normalizedStatus,
            String validationStatus,
            Long normalizedBenefitId,
            Long matchedPlaceId,
            String errorMessage,
            LocalDateTime collectedAt
    ) {
    }
}
