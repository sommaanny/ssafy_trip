package com.hyetakroute.backend.crawl;

public record BatchJobRunResponse(
        Long jobExecutionId,
        String jobName,
        String status,
        String exitCode
) {
}
