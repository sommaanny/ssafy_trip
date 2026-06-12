package com.hyetakroute.backend.trip;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record TripPlanDetailResponse(
        Long id,
        String title,
        String region,
        LocalDate startDate,
        LocalDate endDate,
        int headcount,
        int budgetPerPerson,
        Integer budgetMin,
        Integer budgetMax,
        String selectedBenefitType,
        String selectedTheme,
        TripCostSummaryResponse costSummary,
        List<TripDayDetailResponse> days,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
