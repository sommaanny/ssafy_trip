package com.hyetakroute.backend.trip;

import java.time.LocalDate;
import java.util.List;

public record TripDayDetailResponse(
        int dayNumber,
        LocalDate tripDate,
        List<PlanItemDetailResponse> items
) {
}
