package com.hyetakroute.backend.crawl;

import java.time.LocalDate;

record RawBenefitDocument(
        Long crawlRunId,
        Long crawlSourceId,
        String sourceUrl,
        String title,
        String rawText,
        String rawHtml,
        String imageUrlsJson,
        boolean imageOcrRequired,
        LocalDate publishedAt,
        String contentHash
) {
}
