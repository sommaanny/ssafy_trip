package com.hyetakroute.backend.trip;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PlanItemBenefitRequest(
        @NotNull Long benefitId,
        @NotBlank String calculationType,
        @Min(0) int appliedDiscountAmount,
        String note
) {
}
