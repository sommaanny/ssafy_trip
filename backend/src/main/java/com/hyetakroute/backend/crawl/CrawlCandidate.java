package com.hyetakroute.backend.crawl;

import java.time.LocalDate;

record CrawlCandidate(
        String sourceUrl,
        String title,
        LocalDate publishedAt
) {
}
