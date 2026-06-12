package com.hyetakroute.backend.trip;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.List;

public record PlanItemRequest(
        Long placeId,
        @NotBlank String itemType,
        @NotBlank String title,
        String address,
        LocalTime visitTime,
        @Min(0) int baseCost,
        @Min(0) int discountAmount,
        @Min(0) int finalCost,
        String memo,
        @Min(0) int sortOrder,
        @Valid @NotNull List<PlanItemBenefitRequest> benefits
) {
}
