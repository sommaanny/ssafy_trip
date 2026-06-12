package com.hyetakroute.backend.trip;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record TripDayRequest(
        @Min(1) int dayNumber,
        @NotNull LocalDate tripDate,
        @Valid List<PlanItemRequest> items
) {
}
