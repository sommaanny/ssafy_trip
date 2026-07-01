package com.hyetakroute.backend.ai;

import java.time.LocalDate;

public record NormalizedBenefit(
        boolean isBenefit,
        String title,
        String benefitType,
        String region,
        String placeName,
        String targetCategory,
        String discountType,
        Integer discountValue,
        LocalDate startDate,
        LocalDate endDate,
        String conditionText,
        String applyMethod,
        String officialUrl,
        String calculationType,
        Double confidenceScore
) {
}
