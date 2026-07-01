package com.hyetakroute.backend.ai;

import java.time.LocalDate;

public record RawBenefitDocumentForNormalization(
        Long id,
        String sourceUrl,
        String title,
        String rawText,
        String rawHtml,
        String imageUrlsJson,
        LocalDate publishedAt
) {
}
