package com.hyetakroute.backend.crawl;

public record CrawlRunResponse(
        Long crawlRunId,
        int collectedCount,
        int failedCount
) {
}
