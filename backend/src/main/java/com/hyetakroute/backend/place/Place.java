package com.hyetakroute.backend.place;

public record Place(
        Long id,
        String name,
        String category,
        String region,
        String address,
        Double latitude,
        Double longitude,
        String description,
        String theme,
        Integer baseCost,
        String sourceUrl
) {
}
