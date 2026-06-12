package com.hyetakroute.backend.trip;

import jakarta.validation.constraints.Min;

public record TripCostSummaryRequest(
        @Min(0) int totalCost,
        @Min(0) int autoDiscountTotal,
        @Min(0) int finalEstimatedCost,
        @Min(0) int estimatedCostPerPerson,
        int budgetGapPerPerson
) {
}
