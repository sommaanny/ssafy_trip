package com.hyetakroute.backend.trip;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record TripPlanCreateRequest(
        @NotBlank String title,
        @NotBlank String region,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @Min(1) int headcount,
        @Min(0) int budgetPerPerson,
        Integer budgetMin,
        Integer budgetMax,
        String selectedBenefitType,
        String selectedTheme,
        @Valid @NotEmpty List<TripDayRequest> days,
        @Valid @NotNull TripCostSummaryRequest costSummary
) {
}
