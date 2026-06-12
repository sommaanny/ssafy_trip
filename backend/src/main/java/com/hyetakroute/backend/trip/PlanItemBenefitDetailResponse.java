package com.hyetakroute.backend.trip;

public record PlanItemBenefitDetailResponse(
        Long benefitId,
        String title,
        String calculationType,
        int appliedDiscountAmount,
        String note
) {
}
