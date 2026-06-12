package com.hyetakroute.backend.benefit;

import java.time.LocalDate;

public record Benefit(
        Long id,
        String title,
        String benefitType,
        String region,
        String targetCategory,
        String discountType,
        Integer discountValue,
        LocalDate startDate,
        LocalDate endDate,
        String conditionText,
        String applyMethod,
        String officialUrl,
        String calculationType,
        String sourceName,
        String sourceUrl
) {
}
