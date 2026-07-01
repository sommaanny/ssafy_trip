package com.hyetakroute.backend.trip;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TripPlanListResponse(
        Long id,
        String title,
        String region,
        LocalDate startDate,
        LocalDate endDate,
        int headcount,
        int finalEstimatedCost,
        int estimatedCostPerPerson,
        LocalDateTime updatedAt
) {
}
