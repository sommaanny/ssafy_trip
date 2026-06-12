package com.hyetakroute.backend.trip;

public record TripCostSummaryResponse(
        int totalCost,
        int autoDiscountTotal,
        int finalEstimatedCost,
        int estimatedCostPerPerson,
        int budgetGapPerPerson
) {
}
