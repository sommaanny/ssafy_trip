package com.hyetakroute.backend.trip;

import java.time.LocalTime;
import java.util.List;

public record PlanItemDetailResponse(
        Long id,
        Long placeId,
        String itemType,
        String title,
        String address,
        LocalTime visitTime,
        int baseCost,
        int discountAmount,
        int finalCost,
        String memo,
        int sortOrder,
        List<PlanItemBenefitDetailResponse> benefits
) {
}
