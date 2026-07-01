package com.hyetakroute.backend.ai;

public record BenefitNormalizationResult(
        int processedCount,
        int normalizedCount,
        int skippedCount,
        int failedCount
) {
}
